package vip.xiaonuo.client.modular.forumpostuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.forumpostuser.entity.ForumPostUser;
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserCreateSubmitParam;
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserIdParam;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserCreateSubmitResult;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserResult;

import java.util.List;

public interface ForumPostUserService extends IService<ForumPostUser> {

    ForumPostUserCreateSubmitResult createAndSubmit(ForumPostUserCreateSubmitParam forumPostUserCreateSubmitParam);

    List<ForumPostUserResult> getPostList(String categoryId);

    ForumPostUserResult detail(String postId);

    List<ForumPostUserResult> getPostListByTitle(String title);

    void like(ForumPostUserIdParam forumPostUserIdParam);
}
