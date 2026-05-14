package vip.xiaonuo.client.modular.forumcommentuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.forumcommentuser.entity.ForumCommentUser;
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserAddParam;
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserIdParam;
import vip.xiaonuo.client.modular.forumcommentuser.result.ForumCommentUserResult;

import java.util.List;

/**
 * 论坛帖子评论 Service 接口
 */
public interface ForumCommentUserService extends IService<ForumCommentUser> {

    /**
     * 获取论坛帖子评论列表
     */
    List<ForumCommentUserResult> list(String postId);

    /**
     * 发布论坛帖子评论
     */
    void add(ForumCommentUserAddParam forumCommentUserAddParam);

    /**
     * 点赞或取消点赞论坛评论
     */
    void like(ForumCommentUserIdParam forumCommentUserIdParam);
}
