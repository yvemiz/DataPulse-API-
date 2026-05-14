package vip.xiaonuo.client.modular.forumpostuser.controller;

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
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserCreateSubmitParam;
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserIdParam;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserCreateSubmitResult;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserResult;
import vip.xiaonuo.client.modular.forumpostuser.service.ForumPostUserService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;

@Tag(name = "论坛帖子控制器")
@RestController
@Validated
public class ForumPostUserController {

    @Resource
    private ForumPostUserService forumPostUserService;

    @Operation(summary = "创建论坛帖子并提交发布")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/forumpostuser/createAndSubmit")
    public CommonResult<ForumPostUserCreateSubmitResult> createAndSubmit(@RequestBody @Validated ForumPostUserCreateSubmitParam forumPostUserCreateSubmitParam) {
        return CommonResult.data(forumPostUserService.createAndSubmit(forumPostUserCreateSubmitParam));
    }

    @Operation(summary = "获取论坛帖子列表")
    @GetMapping("/client/forumpostuser/list")
    public CommonResult<List<ForumPostUserResult>> list(@RequestParam(value = "categoryId", required = false) String categoryId) {
        return CommonResult.data(forumPostUserService.getPostList(categoryId));
    }

    @Operation(summary = "获取论坛帖子详情")
    @GetMapping("/client/forumpostuser/detail")
    public CommonResult<ForumPostUserResult> detail(@RequestParam("postId") String postId) {
        return CommonResult.data(forumPostUserService.detail(postId));
    }

    @Operation(summary = "根据标题搜索论坛帖子")
    @GetMapping("/client/forumpostuser/search")
    public CommonResult<List<ForumPostUserResult>> search(@RequestParam("title") String title) {
        return CommonResult.data(forumPostUserService.getPostListByTitle(title));
    }

    @Operation(summary = "点赞论坛帖子")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/forumpostuser/like")
    public CommonResult<String> like(@RequestBody @Validated ForumPostUserIdParam forumPostUserIdParam) {
        forumPostUserService.like(forumPostUserIdParam);
        return CommonResult.ok();
    }
}
