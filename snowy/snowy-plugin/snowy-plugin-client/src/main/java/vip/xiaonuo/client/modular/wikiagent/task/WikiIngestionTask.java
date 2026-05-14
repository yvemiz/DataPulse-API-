package vip.xiaonuo.client.modular.wikiagent.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.xiaonuo.client.modular.wikiagent.config.WikiAgentProperties;
import vip.xiaonuo.client.modular.wikiagent.service.WikiAgentService;

/**
 * Wiki摄入定时任务
 * 每天凌晨2点执行
 *
 * @author yy
 * @date  2026/05/04
 **/
@Slf4j
@Component
public class WikiIngestionTask {

    @Resource
    private WikiAgentProperties wikiAgentProperties;

    @Resource
    private WikiAgentService wikiAgentService;

    @Scheduled(cron = "${wiki.agent.ingest-cron:0 0 2 * * ?}")
    public void run() {
        if (!wikiAgentProperties.getEnabled()) {
            return;
        }
        log.info("[WikiAgent] 定时Ingest任务开始");
        long start = System.currentTimeMillis();
        try {
            wikiAgentService.runIngest();
        } catch (Exception e) {
            log.error("[WikiAgent] 定时Ingest任务异常", e);
        }
        log.info("[WikiAgent] 定时Ingest任务结束, 耗时: {}ms", System.currentTimeMillis() - start);
    }
}
