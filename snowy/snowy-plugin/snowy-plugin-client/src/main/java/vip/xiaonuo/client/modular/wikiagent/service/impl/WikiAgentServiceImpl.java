package vip.xiaonuo.client.modular.wikiagent.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.wikiagent.config.WikiAgentProperties;
import vip.xiaonuo.client.modular.wikiagent.entity.WikiAgentQueryLog;
import vip.xiaonuo.client.modular.wikiagent.entity.WikiIngestLog;
import vip.xiaonuo.client.modular.wikiagent.mapper.WikiAgentQueryLogMapper;
import vip.xiaonuo.client.modular.wikiagent.mapper.WikiIngestLogMapper;
import vip.xiaonuo.client.modular.wikiagent.result.AgentHistoryResult;
import vip.xiaonuo.client.modular.wikiagent.result.AgentQueryResult;
import vip.xiaonuo.client.modular.wikiagent.service.WikiAgentService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Wiki Agent服务实现
 *
 * @author yy
 * @date  2026/05/04
 **/
@Slf4j
@Service
public class WikiAgentServiceImpl implements WikiAgentService {

    @Resource
    private WikiAgentProperties wikiAgentProperties;

    @Resource
    private WikiAgentQueryLogMapper wikiAgentQueryLogMapper;

    @Resource
    private vip.xiaonuo.client.modular.wikiagent.mapper.WikiIngestLogMapper wikiIngestLogMapper;

    @Override
    public AgentQueryResult query(String userId, String query) {
        long startTime = System.currentTimeMillis();
        String queryId = IdUtil.fastSimpleUUID();

        // 记录查询日志（初始状态）
        WikiAgentQueryLog queryLog = new WikiAgentQueryLog();
        queryLog.setQueryId(queryId);
        queryLog.setUserId(userId);
        queryLog.setQueryText(query);
        queryLog.setResponseStatus(0);
        try {
            wikiAgentQueryLogMapper.insert(queryLog);
        } catch (Exception e) {
            log.warn("[WikiAgent] 记录查询日志失败: {}", e.getMessage());
        }

        AgentQueryResult result = new AgentQueryResult();

        try {
            // 调用Python agent.py
            String rawOutput = executePythonScript("agent.py", query);
            log.debug("[WikiAgent] Python输出: {}", rawOutput);

            // 过滤掉JSON前的非JSON内容（如Python警告信息）
            String jsonOutput = rawOutput;
            int jsonStart = rawOutput.indexOf('{');
            if (jsonStart > 0) {
                jsonOutput = rawOutput.substring(jsonStart);
            }

            // 解析JSON结果
            JSONObject json = JSONUtil.parseObj(jsonOutput);
            String status = json.getStr("status", "error");

            if ("success".equals(status)) {
                result.setAnswer(json.getStr("answer", ""));
                List<Map<String, String>> citations = new ArrayList<>();
                Object citationsObj = json.get("citations");
                if (citationsObj instanceof List) {
                    for (Object c : (List<?>) citationsObj) {
                        if (c instanceof JSONObject) {
                            JSONObject cit = (JSONObject) c;
                            Map<String, String> map = new HashMap<>();
                            map.put("title", cit.getStr("title", ""));
                            String id = cit.getStr("id", null);
                            if (id != null && !id.isEmpty()) {
                                map.put("id", id);
                            }
                            citations.add(map);
                        } else if (c instanceof String) {
                            // 兼容旧格式：纯字符串标题
                            Map<String, String> map = new HashMap<>();
                            map.put("title", c.toString());
                            citations.add(map);
                        }
                    }
                }
                result.setCitations(citations);

                // 更新查询日志
                queryLog.setAnswerText(result.getAnswer());
                queryLog.setWikiFilesRead(JSONUtil.toJsonStr(json.get("wiki_files_read")));
                queryLog.setResponseStatus(1);
            } else {
                String error = json.getStr("error", "未知错误");
                result.setAnswer("抱歉，AI服务暂时不可用，请稍后再试。");
                result.setCitations(Collections.emptyList());
                queryLog.setResponseStatus(2);
                queryLog.setErrorMessage(error);
            }
        } catch (Exception e) {
            log.error("[WikiAgent] 查询失败: ", e);
            result.setAnswer("抱歉，AI服务暂时不可用，请稍后再试。");
            result.setCitations(Collections.emptyList());
            queryLog.setResponseStatus(2);
            queryLog.setErrorMessage(e.getMessage());
        }

        queryLog.setLatencyMs((int) (System.currentTimeMillis() - startTime));
        try {
            wikiAgentQueryLogMapper.updateById(queryLog);
        } catch (Exception e) {
            log.warn("[WikiAgent] 更新查询日志失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    public List<AgentHistoryResult> getHistory(String userId) {
        try {
            List<WikiAgentQueryLog> logs = wikiAgentQueryLogMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WikiAgentQueryLog>()
                    .eq(WikiAgentQueryLog::getUserId, userId)
                    .eq(WikiAgentQueryLog::getResponseStatus, 1)
                    .orderByAsc(WikiAgentQueryLog::getCreateTime)
            );

            // 构建wiki文件名→source_id的映射
            Map<String, String> wikiIdMap = new HashMap<>();
            try {
                List<WikiIngestLog> ingestLogs = wikiIngestLogMapper.selectList(null);
                for (WikiIngestLog il : ingestLogs) {
                    if (il.getWikiFileName() != null) {
                        // "entities/全国天气预报查询.md" → "全国天气预报查询"
                        String title = il.getWikiFileName().replace(".md", "");
                        int slashIdx = title.lastIndexOf('/');
                        if (slashIdx >= 0) title = title.substring(slashIdx + 1);
                        wikiIdMap.put(title, il.getSourceId());
                    }
                }
            } catch (Exception e) {
                log.warn("[WikiAgent] 加载ingest日志映射失败: {}", e.getMessage());
            }

            List<AgentHistoryResult> results = new ArrayList<>();
            for (WikiAgentQueryLog ql : logs) {
                AgentHistoryResult r = new AgentHistoryResult();
                r.setQueryId(ql.getQueryId());
                r.setQueryText(ql.getQueryText());
                r.setAnswerText(ql.getAnswerText());
                r.setCreateTime(ql.getCreateTime());

                // 解析wikiFilesRead JSON，按答案中实际引用过滤，为每个引用补上ID
                List<Map<String, String>> citations = new ArrayList<>();
                if (ql.getWikiFilesRead() != null && ql.getAnswerText() != null) {
                    try {
                        String answer = ql.getAnswerText();
                        cn.hutool.json.JSONArray files = JSONUtil.parseArray(ql.getWikiFilesRead());
                        for (Object f : files) {
                            String title = f.toString();
                            // 只保留在答案中实际出现的引用
                            if (answer.contains("[[" + title + "]]") || answer.contains(title)) {
                                Map<String, String> cit = new HashMap<>();
                                cit.put("title", title);
                                String sid = wikiIdMap.get(title);
                                if (sid != null) {
                                    cit.put("id", sid);
                                }
                                citations.add(cit);
                            }
                        }
                    } catch (Exception e) {
                        log.warn("[WikiAgent] 解析wikiFilesRead失败: {}", e.getMessage());
                    }
                }
                r.setCitations(citations);
                results.add(r);
            }
            return results;
        } catch (Exception e) {
            log.warn("[WikiAgent] 查询历史记录失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", wikiAgentProperties.getEnabled());

        if (wikiAgentProperties.getEnabled()) {
            // 检查wiki目录
            File wikiDir = new File(wikiAgentProperties.getWikiPath());
            boolean wikiExists = wikiDir.exists();
            status.put("wiki_exists", wikiExists);

            if (wikiExists) {
                // 统计wiki页面数
                int pageCount = 0;
                for (String subDir : Arrays.asList("entities", "sources", "concepts")) {
                    File dir = new File(wikiDir, "wiki/" + subDir);
                    if (dir.exists()) {
                        File[] files = dir.listFiles((d, name) -> name.endsWith(".md"));
                        if (files != null) pageCount += files.length;
                    }
                }
                status.put("page_count", pageCount);
            }
        }

        return status;
    }

    @Override
    public void runIngest() {
        if (!wikiAgentProperties.getEnabled()) {
            log.warn("[WikiAgent] Agent已禁用，跳过ingest");
            return;
        }
        try {
            log.info("[WikiAgent] 开始执行ingest...");
            String output = executePythonScript("ingest.py");
            log.info("[WikiAgent] Ingest完成: {}", output);
        } catch (Exception e) {
            log.error("[WikiAgent] Ingest失败: ", e);
        }
    }

    @Override
    public void runLint() {
        if (!wikiAgentProperties.getEnabled()) {
            log.warn("[WikiAgent] Agent已禁用，跳过lint");
            return;
        }
        try {
            log.info("[WikiAgent] 开始执行lint...");
            String output = executePythonScript("lint.py");
            log.info("[WikiAgent] Lint完成: {}", output);
        } catch (Exception e) {
            log.error("[WikiAgent] Lint失败: ", e);
        }
    }

    /**
     * 执行Python脚本，通过stdin传递参数
     */
    private String executePythonScript(String scriptName, String... stdinArgs) throws Exception {
        String pythonPath = wikiAgentProperties.getPythonPath();
        String wikiPath = wikiAgentProperties.getWikiPath();

        // 解析wikiPath为绝对路径（相对于当前工作目录）
        File wikiDir = new File(wikiPath);
        if (!wikiDir.isAbsolute()) {
            wikiDir = new File(System.getProperty("user.dir"), wikiPath);
        }
        wikiPath = wikiDir.getAbsolutePath();
        log.info("[WikiAgent] 工作目录: {}", wikiPath);

        String scriptPath = wikiPath + "/scripts/" + scriptName;
        File scriptFile = new File(scriptPath);
        if (!scriptFile.exists()) {
            log.error("[WikiAgent] 脚本不存在: {}", scriptPath);
            throw new FileNotFoundException("Python脚本不存在: " + scriptPath);
        }

        List<String> command = new ArrayList<>();
        // 优先使用conda环境，否则用pythonPath
        String condaEnv = wikiAgentProperties.getCondaEnv();
        if (condaEnv != null && !condaEnv.isEmpty()) {
            String condaPython = resolveCondaPython(condaEnv);
            if (condaPython != null) {
                // 直接使用conda环境的python（绕过conda run在Windows上的GBK编码bug）
                command.add(condaPython);
            } else {
                // fallback: 使用conda run（Linux/Mac正常，Windows可能有编码问题）
                command.add("conda");
                command.add("run");
                command.add("-n");
                command.add(condaEnv);
                command.add("python");
            }
        } else {
            command.add(pythonPath);
        }
        command.add("-m");
        command.add("scripts." + scriptName.replace(".py", ""));

        // 将查询内容作为命令行参数传递（避免stdin在cmd/conda管道中丢失）
        if (stdinArgs != null && stdinArgs.length > 0 && stdinArgs[0] != null && !stdinArgs[0].isEmpty()) {
            command.add(stdinArgs[0]);
        }

        log.info("[WikiAgent] 执行命令: dir={}, cmd={}", wikiPath, String.join(" ", command));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(new File(wikiPath));
        pb.redirectErrorStream(true);
        // 强制Python使用UTF-8输出（Windows默认使用GBK，会导致中文乱码）
        pb.environment().put("PYTHONIOENCODING", "utf-8");

        long start = System.currentTimeMillis();
        Process process = pb.start();
        boolean finished = process.waitFor(wikiAgentProperties.getProcessTimeout(), TimeUnit.MILLISECONDS);
        long elapsed = System.currentTimeMillis() - start;

        String output;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            output = sb.toString().trim();
        }

        log.info("[WikiAgent] 脚本执行完毕 (exit={}, {}ms), 输出长度={}", process.exitValue(), elapsed, output.length());

        if (!finished) {
            process.destroyForcibly();
            log.error("[WikiAgent] 脚本执行超时(>{}ms), 输出: {}", wikiAgentProperties.getProcessTimeout(), output);
            throw new RuntimeException("Python脚本执行超时: " + scriptName);
        }

        int exitCode = process.exitValue();
        if (exitCode != 0) {
            log.error("[WikiAgent] 脚本执行失败 (exit={}), 输出:\n{}", exitCode, output);
            throw new RuntimeException("Python脚本执行失败 (exit=" + exitCode + "):\n" + output);
        }

        if (output.length() > 500) {
            log.info("[WikiAgent] 脚本输出(前500字符): {}", output.substring(0, 500));
        } else {
            log.info("[WikiAgent] 脚本输出: {}", output);
        }
        return output;
    }

    /**
     * 解析conda环境中的Python路径
     * 优先从CONDA_ROOT环境变量构造路径，避免使用conda run（Windows有GBK编码bug）
     */
    private String resolveCondaPython(String envName) {
        // 尝试从CONDA_ROOT或CONDA_EXE环境变量获取conda安装目录
        String condaRoot = System.getenv("CONDA_ROOT");
        if (condaRoot == null || condaRoot.isEmpty()) {
            String condaExe = System.getenv("CONDA_EXE");
            if (condaExe != null && !condaExe.isEmpty()) {
                // CONDA_EXE是 conda.exe 的完整路径，其父目录的父目录就是conda根目录
                File condaDir = new File(condaExe).getParentFile();
                if (condaDir != null) {
                    condaDir = condaDir.getParentFile();
                }
                if (condaDir != null) {
                    condaRoot = condaDir.getAbsolutePath();
                }
            }
        }
        if (condaRoot != null && !condaRoot.isEmpty()) {
            String pythonPath = condaRoot + "\\envs\\" + envName + "\\python.exe";
            File pythonFile = new File(pythonPath);
            if (pythonFile.exists()) {
                log.info("[WikiAgent] 使用conda环境Python: {}", pythonPath);
                return pythonPath;
            }
        }
        // 尝试几个常见路径
        String[] candidates = {
            "D:\\miniconda\\envs\\" + envName + "\\python.exe",
            System.getProperty("user.home") + "\\miniconda3\\envs\\" + envName + "\\python.exe",
            System.getProperty("user.home") + "\\miniconda\\envs\\" + envName + "\\python.exe",
            System.getProperty("user.home") + "\\anaconda3\\envs\\" + envName + "\\python.exe",
        };
        for (String candidate : candidates) {
            File f = new File(candidate);
            if (f.exists()) {
                log.info("[WikiAgent] 使用conda环境Python: {}", candidate);
                return candidate;
            }
        }
        log.warn("[WikiAgent] 找不到conda环境({})的Python路径，回退到conda run", envName);
        return null;
    }
}
