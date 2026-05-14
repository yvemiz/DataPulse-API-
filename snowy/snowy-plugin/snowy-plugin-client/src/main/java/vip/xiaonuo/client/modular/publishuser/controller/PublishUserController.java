package vip.xiaonuo.client.modular.publishuser.controller;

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
import vip.xiaonuo.client.modular.publishuser.param.PublishUserAddParam;
import vip.xiaonuo.client.modular.publishuser.param.PublishUserCreateSubmitParam;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserCreateSubmitResult;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserResult;
import vip.xiaonuo.client.modular.publishuser.service.PublishUserService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;

/**
 * Client publish controller.
 */
@Tag(name = "API发布控制器")
@RestController
@Validated
public class PublishUserController {

    @Resource
    private PublishUserService publishUserService;

    @Operation(summary = "创建API并提交发布申请")
    @PostMapping("/client/publishuser/createAndSubmit")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<PublishUserCreateSubmitResult> createAndSubmit(@RequestBody @Validated PublishUserCreateSubmitParam publishUserCreateSubmitParam) {
        return CommonResult.data(publishUserService.createAndSubmit(publishUserCreateSubmitParam));
    }

    @Operation(summary = "提交API发布申请")
    @PostMapping("/client/publishuser/add")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<String> add(@RequestBody @Validated PublishUserAddParam publishUserAddParam) {
        return CommonResult.data(publishUserService.add(publishUserAddParam));
    }

    @Operation(summary = "获取我的API发布列表")
    @GetMapping("/client/publishuser/list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<List<PublishUserResult>> list(@RequestParam(value = "auditStatus", required = false) Integer auditStatus) {
        return CommonResult.data(publishUserService.myList(auditStatus));
    }

    @Operation(summary = "获取API发布详情")
    @GetMapping("/client/publishuser/detail")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<PublishUserResult> detail(@RequestParam("publishId") String publishId) {
        return CommonResult.data(publishUserService.detail(publishId));
    }
}
