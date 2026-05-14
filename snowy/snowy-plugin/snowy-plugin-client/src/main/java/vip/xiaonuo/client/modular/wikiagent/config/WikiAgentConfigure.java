package vip.xiaonuo.client.modular.wikiagent.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import java.io.File;
import java.time.Duration;

/**
 * Wiki Agent配置
 *
 * @author yy
 * @date  2026/05/04
 **/
@Slf4j
@Configuration
public class WikiAgentConfigure {

    @Resource
    private WikiAgentProperties wikiAgentProperties;

    @Bean
    public RestTemplate wikiAgentRestTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofSeconds(60))
                .build();
    }

    @PostConstruct
    public void checkPythonAndWiki() {
        if (!wikiAgentProperties.getEnabled()) {
            log.warn("[WikiAgent] Agent功能已禁用");
            return;
        }

        // 检查wiki目录是否存在
        File wikiDir = new File(wikiAgentProperties.getWikiPath());
        if (!wikiDir.exists()) {
            log.warn("[WikiAgent] Wiki目录不存在: {}", wikiDir.getAbsolutePath());
        } else {
            log.info("[WikiAgent] Wiki目录: {}", wikiDir.getAbsolutePath());
        }

        // 检查Python
        try {
            ProcessBuilder pb = new ProcessBuilder(wikiAgentProperties.getPythonPath(), "--version");
            Process process = pb.start();
            boolean finished = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            if (finished) {
                String version = new String(process.getInputStream().readAllBytes()).trim();
                log.info("[WikiAgent] Python: {}", version);
            }
        } catch (Exception e) {
            log.warn("[WikiAgent] Python检查失败: {}", e.getMessage());
        }

        // 检查DeepSeek API key
        String apiKey = wikiAgentProperties.getDeepseekApiKey();
        if (apiKey == null || apiKey.isEmpty() || apiKey.contains("your-")) {
            log.warn("[WikiAgent] DeepSeek API key未配置，请设置 wiki.agent.deepseek-api-key");
        }
    }
}
