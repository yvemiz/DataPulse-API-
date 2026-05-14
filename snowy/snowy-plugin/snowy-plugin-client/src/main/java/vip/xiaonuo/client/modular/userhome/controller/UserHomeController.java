package vip.xiaonuo.client.modular.userhome.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.userhome.result.UserHomeDetailResult;
import vip.xiaonuo.client.modular.userhome.service.UserHomeService;
import vip.xiaonuo.common.pojo.CommonResult;

@Tag(name = "用户主页")
@RestController
@Validated
public class UserHomeController {

    @Resource
    private UserHomeService userHomeService;

    @Operation(summary = "查看用户主页")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/userhome/detail")
    public CommonResult<UserHomeDetailResult> detail(@RequestParam("userId") @NotBlank(message = "userId不能为空") String userId) {
        return CommonResult.data(userHomeService.detail(userId));
    }
}
