package vip.xiaonuo.client.modular.subscribeuser.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.subscribeuser.param.SubscribeUserApiIdParam;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserResult;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserStatusResult;
import vip.xiaonuo.client.modular.subscribeuser.service.SubscribeUserService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;

@Tag(name = "Subscribe User")
@RestController
@Validated
public class SubscribeUserController {

    @Resource
    private SubscribeUserService subscribeUserService;

    @Operation(summary = "Subscribe API")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/subscribeuser/subscribe")
    public CommonResult<String> subscribe(@RequestBody @Validated SubscribeUserApiIdParam subscribeUserApiIdParam) {
        subscribeUserService.subscribe(subscribeUserApiIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Cancel API subscription")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/subscribeuser/cancel")
    public CommonResult<String> cancel(@RequestBody @Validated SubscribeUserApiIdParam subscribeUserApiIdParam) {
        subscribeUserService.cancel(subscribeUserApiIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Get API subscription status")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/subscribeuser/status")
    public CommonResult<SubscribeUserStatusResult> status(@RequestParam("apiId") String apiId) {
        return CommonResult.data(subscribeUserService.status(apiId));
    }

    @Operation(summary = "Check API call permission")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/subscribeuser/callPermission")
    public CommonResult<SubscribeUserStatusResult> callPermission(@RequestParam("apiId") String apiId) {
        return CommonResult.data(subscribeUserService.callPermission(apiId));
    }

    @Operation(summary = "Get my subscription list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/subscribeuser/list")
    public CommonResult<List<SubscribeUserResult>> list(@RequestParam(value = "status", required = false) Integer status) {
        return CommonResult.data(subscribeUserService.myList(status));
    }
}
