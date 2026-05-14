package vip.xiaonuo.client.modular.usercenter.controller;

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
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiIdParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiUpdateParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyCommentQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostIdParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostUpdateParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMySubscribeQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterProfileUpdateParam;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyApiResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyCommentResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyPostResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMySubscribeResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterProfileResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterStatResult;
import vip.xiaonuo.client.modular.usercenter.service.UserCenterService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;

@Tag(name = "User Center")
@RestController
@Validated
public class UserCenterController {

    @Resource
    private UserCenterService userCenterService;

    @Operation(summary = "Get my profile")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/profile")
    public CommonResult<UserCenterProfileResult> profile() {
        return CommonResult.data(userCenterService.profile());
    }

    @Operation(summary = "Update my profile")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/profile/update")
    public CommonResult<String> updateProfile(@RequestBody @Validated UserCenterProfileUpdateParam userCenterProfileUpdateParam) {
        userCenterService.updateProfile(userCenterProfileUpdateParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Get user center statistics")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/stat")
    public CommonResult<UserCenterStatResult> stat() {
        return CommonResult.data(userCenterService.stat());
    }

    @Operation(summary = "Get my API list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/myApi/list")
    public CommonResult<List<UserCenterMyApiResult>> myApiList(@Validated UserCenterMyApiQueryParam userCenterMyApiQueryParam) {
        return CommonResult.data(userCenterService.myApiList(userCenterMyApiQueryParam));
    }

    @Operation(summary = "Get my API detail")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/myApi/detail")
    public CommonResult<UserCenterMyApiResult> myApiDetail(@Validated UserCenterMyApiIdParam userCenterMyApiIdParam) {
        return CommonResult.data(userCenterService.myApiDetail(userCenterMyApiIdParam));
    }

    @Operation(summary = "Update my API")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myApi/update")
    public CommonResult<String> updateMyApi(@RequestBody @Validated UserCenterMyApiUpdateParam userCenterMyApiUpdateParam) {
        userCenterService.updateMyApi(userCenterMyApiUpdateParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Put my API online")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myApi/online")
    public CommonResult<String> onlineMyApi(@RequestBody @Validated UserCenterMyApiIdParam userCenterMyApiIdParam) {
        userCenterService.onlineMyApi(userCenterMyApiIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Put my API offline")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myApi/offline")
    public CommonResult<String> offlineMyApi(@RequestBody @Validated UserCenterMyApiIdParam userCenterMyApiIdParam) {
        userCenterService.offlineMyApi(userCenterMyApiIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Resubmit my API audit")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myApi/resubmit")
    public CommonResult<String> resubmitMyApi(@RequestBody @Validated UserCenterMyApiIdParam userCenterMyApiIdParam) {
        userCenterService.resubmitMyApi(userCenterMyApiIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Get my post list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/myPost/list")
    public CommonResult<List<UserCenterMyPostResult>> myPostList(@Validated UserCenterMyPostQueryParam userCenterMyPostQueryParam) {
        return CommonResult.data(userCenterService.myPostList(userCenterMyPostQueryParam));
    }

    @Operation(summary = "Get my post detail")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/myPost/detail")
    public CommonResult<UserCenterMyPostResult> myPostDetail(@RequestParam("postId") String postId) {
        return CommonResult.data(userCenterService.myPostDetail(postId));
    }

    @Operation(summary = "Update my post")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myPost/update")
    public CommonResult<String> updateMyPost(@RequestBody @Validated UserCenterMyPostUpdateParam userCenterMyPostUpdateParam) {
        userCenterService.updateMyPost(userCenterMyPostUpdateParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Put my post online")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myPost/online")
    public CommonResult<String> onlineMyPost(@RequestBody @Validated UserCenterMyPostIdParam userCenterMyPostIdParam) {
        userCenterService.onlineMyPost(userCenterMyPostIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Put my post offline")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myPost/offline")
    public CommonResult<String> offlineMyPost(@RequestBody @Validated UserCenterMyPostIdParam userCenterMyPostIdParam) {
        userCenterService.offlineMyPost(userCenterMyPostIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Resubmit my post audit")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/usercenter/myPost/resubmit")
    public CommonResult<String> resubmitMyPost(@RequestBody @Validated UserCenterMyPostIdParam userCenterMyPostIdParam) {
        userCenterService.resubmitMyPost(userCenterMyPostIdParam);
        return CommonResult.ok();
    }

    @Operation(summary = "Get my subscribe list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/mySubscribe/list")
    public CommonResult<List<UserCenterMySubscribeResult>> mySubscribeList(@Validated UserCenterMySubscribeQueryParam userCenterMySubscribeQueryParam) {
        return CommonResult.data(userCenterService.mySubscribeList(userCenterMySubscribeQueryParam));
    }

    @Operation(summary = "Get my comment list")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/usercenter/myComment/list")
    public CommonResult<List<UserCenterMyCommentResult>> myCommentList(@Validated UserCenterMyCommentQueryParam userCenterMyCommentQueryParam) {
        return CommonResult.data(userCenterService.myCommentList(userCenterMyCommentQueryParam));
    }
}
