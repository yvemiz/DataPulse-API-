package vip.xiaonuo.client.modular.wikiagent.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.xiaonuo.client.modular.wikiagent.config.WikiAgentProperties;
import vip.xiaonuo.client.modular.wikiagent.service.WikiAgentService;

/**
 * Wiki Lint定时任务
 * 每周日凌晨3点执行
 *
 * @author yy
 * @date  2026/05/04
 **/
@Slf4j
@Component
public class WikiLintTask {

    @Resource
    private WikiAgentProperties wikiAgentProperties;

    @Resource
    private WikiAgentService wikiAgentService;

    @Scheduled(cron = "${wiki.agent.lint-cron:0 0 3 * * 0}")
    public void run() {
        if (!wikiAgentProperties.getEnabled()) {
            return;
        }
        log.info("[WikiAgent] 定时Lint任务开始");
        long start = System.currentTimeMillis();
        try {
            wikiAgentService.runLint();
        } catch (Exception e) {
            log.error("[WikiAgent] 定时Lint任务异常", e);
        }
        log.info("[WikiAgent] 定时Lint任务结束, 耗时: {}ms", System.currentTimeMillis() - start);
    }
}
