package vip.xiaonuo.client.modular.wikiagent.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.wikiagent.param.AgentQueryParam;
import vip.xiaonuo.client.modular.wikiagent.result.AgentHistoryResult;
import vip.xiaonuo.client.modular.wikiagent.result.AgentQueryResult;
import vip.xiaonuo.client.modular.wikiagent.service.WikiAgentService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;
import java.util.Map;

/**
 * Wiki Agent控制器
 *
 * @author yy
 * @date  2026/05/04
 **/
@Tag(name = "AI Agent")
@RestController
@Validated
public class WikiAgentController {

    @Resource
    private WikiAgentService wikiAgentService;

    /**
     * 向AI Agent发送查询
     */
    @Operation(summary = "向AI Agent发送查询")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/agent/query")
    public CommonResult<AgentQueryResult> query(@RequestBody @Validated AgentQueryParam param) {
        String userId = StpClientUtil.getLoginIdAsString();
        AgentQueryResult result = wikiAgentService.query(userId, param.getQuery());
        return CommonResult.data(result);
    }

    /**
     * 获取Agent状态
     */
    @Operation(summary = "获取Agent状态")
    @GetMapping("/client/agent/status")
    public CommonResult<Map<String, Object>> status() {
        return CommonResult.data(wikiAgentService.getStatus());
    }

    /**
     * 获取AI Agent历史查询记录
     */
    @Operation(summary = "获取AI Agent历史查询记录")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/agent/history")
    public CommonResult<List<AgentHistoryResult>> history() {
        String userId = StpClientUtil.getLoginIdAsString();
        return CommonResult.data(wikiAgentService.getHistory(userId));
    }
}
