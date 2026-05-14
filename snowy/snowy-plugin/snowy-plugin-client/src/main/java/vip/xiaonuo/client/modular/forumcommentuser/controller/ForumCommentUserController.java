package vip.xiaonuo.client.modular.forumcommentuser.controller;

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
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserAddParam;
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserIdParam;
import vip.xiaonuo.client.modular.forumcommentuser.result.ForumCommentUserResult;
import vip.xiaonuo.client.modular.forumcommentuser.service.ForumCommentUserService;
import vip.xiaonuo.common.pojo.CommonResult;

import java.util.List;

/**
 * 论坛帖子评论控制器
 */
@Tag(name = "论坛帖子评论控制器")
@RestController
@Validated
public class ForumCommentUserController {

    @Resource
    private ForumCommentUserService forumCommentUserService;

    @Operation(summary = "获取论坛帖子评论列表")
    @GetMapping("/client/forumcommentuser/list")
    public CommonResult<List<ForumCommentUserResult>> list(@RequestParam("postId") String postId) {
        return CommonResult.data(forumCommentUserService.list(postId));
    }

    @Operation(summary = "发布论坛帖子评论")
    @PostMapping("/client/forumcommentuser/add")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<String> add(@RequestBody @Validated ForumCommentUserAddParam forumCommentUserAddParam) {
        forumCommentUserService.add(forumCommentUserAddParam);
        return CommonResult.ok();
    }

    @Operation(summary = "点赞论坛评论")
    @PostMapping("/client/forumcommentuser/like")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<String> like(@RequestBody @Validated ForumCommentUserIdParam forumCommentUserIdParam) {
        forumCommentUserService.like(forumCommentUserIdParam);
        return CommonResult.ok();
    }
}
