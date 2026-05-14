package vip.xiaonuo.client.modular.forumpostuser.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.forumcategoryuser.entity.ForumCategoryUser;
import vip.xiaonuo.client.modular.forumcategoryuser.mapper.ForumCategoryUserMapper;
import vip.xiaonuo.client.modular.forumpostuser.entity.ForumPostUser;
import vip.xiaonuo.client.modular.forumpostuser.mapper.ForumPostUserMapper;
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserCreateSubmitParam;
import vip.xiaonuo.client.modular.forumpostuser.param.ForumPostUserIdParam;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserCreateSubmitResult;
import vip.xiaonuo.client.modular.forumpostuser.result.ForumPostUserResult;
import vip.xiaonuo.client.modular.forumpostuser.service.ForumPostUserService;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishUserMapper;
import vip.xiaonuo.client.modular.relation.entity.ClientRelation;
import vip.xiaonuo.client.modular.relation.service.ClientRelationService;
import vip.xiaonuo.client.modular.user.entity.ClientUser;
import vip.xiaonuo.client.modular.user.service.ClientUserService;
import vip.xiaonuo.common.exception.CommonException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ForumPostUserServiceImpl extends ServiceImpl<ForumPostUserMapper, ForumPostUser> implements ForumPostUserService {

    private static final int PUBLISH_TYPE_FORUM_POST = 2;
    private static final int AUDIT_STATUS_PENDING = 0;
    private static final String CATEGORY_FORUM_POST_LIKE = "FORUM_POST_LIKE";

    @Resource
    private ClientUserService clientUserService;

    @Resource
    private ForumCategoryUserMapper forumCategoryUserMapper;

    @Resource
    private PublishUserMapper publishUserMapper;

    @Resource
    private ClientRelationService clientRelationService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ForumPostUserCreateSubmitResult createAndSubmit(ForumPostUserCreateSubmitParam forumPostUserCreateSubmitParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String postId = IdUtil.getSnowflakeNextIdStr();
        String publishId = IdUtil.getSnowflakeNextIdStr();

        ForumCategoryUser forumCategoryUser = forumCategoryUserMapper.selectById(forumPostUserCreateSubmitParam.getCategoryId());
        if (ObjectUtil.isEmpty(forumCategoryUser)) {
            throw new CommonException("论坛分类不存在");
        }
        if (!ObjectUtil.equal(forumCategoryUser.getStatus(), 1)) {
            throw new CommonException("论坛分类已禁用，无法发布帖子");
        }

        PublishUser publishUser = new PublishUser();
        publishUser.setPublishId(publishId);
        publishUser.setUserId(currentUserId);
        publishUser.setPublishType(PUBLISH_TYPE_FORUM_POST);
        publishUser.setRelatedId(postId);
        publishUser.setAuditStatus(AUDIT_STATUS_PENDING);
        publishUserMapper.insert(publishUser);

        ForumPostUser forumPostUser = new ForumPostUser();
        forumPostUser.setPostId(postId);
        forumPostUser.setCategoryId(forumPostUserCreateSubmitParam.getCategoryId());
        forumPostUser.setUserId(currentUserId);
        forumPostUser.setTitle(forumPostUserCreateSubmitParam.getTitle());
        forumPostUser.setLikeCount(0);
        forumPostUser.setViewCount(0);
        forumPostUser.setCommentCount(0);
        forumPostUser.setPostImg(forumPostUserCreateSubmitParam.getPostImg());
        forumPostUser.setPostIntro(forumPostUserCreateSubmitParam.getPostIntro());
        forumPostUser.setContent(forumPostUserCreateSubmitParam.getContent());
        forumPostUser.setStatus(AUDIT_STATUS_PENDING);
        forumPostUser.setPublishId(publishId);
        this.save(forumPostUser);

        ForumPostUserCreateSubmitResult result = new ForumPostUserCreateSubmitResult();
        result.setPostId(postId);
        result.setPublishId(publishId);
        result.setAuditStatus(AUDIT_STATUS_PENDING);
        return result;
    }

    @Override
    public List<ForumPostUserResult> getPostList(String categoryId) {
        LambdaQueryWrapper<ForumPostUser> queryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(categoryId)) {
            queryWrapper.eq(ForumPostUser::getCategoryId, categoryId);
        }

        List<ForumPostUser> postList = this.list(queryWrapper);
        if (CollUtil.isEmpty(postList)) {
            return new ArrayList<>();
        }

        Map<String, ClientUser> userMap = buildUserMap(postList);
        Set<String> likedPostIds = getLikedPostIds();

        List<ForumPostUserResult> resultList = new ArrayList<>();
        for (ForumPostUser post : postList) {
            ForumPostUserResult result = BeanUtil.copyProperties(post, ForumPostUserResult.class);
            ClientUser user = userMap.get(post.getUserId());
            if (user != null) {
                result.setAvatar(user.getAvatar());
                result.setNickname(user.getNickname());
            }
            result.setIsLiked(likedPostIds.contains(post.getPostId()));
            resultList.add(result);
        }
        return resultList;
    }

    @Override
    public ForumPostUserResult detail(String postId) {
        ForumPostUser post = this.getById(postId);
        if (ObjectUtil.isEmpty(post)) {
            return null;
        }
        ForumPostUserResult result = BeanUtil.copyProperties(post, ForumPostUserResult.class);
        if (ObjectUtil.isNotEmpty(post.getUserId())) {
            ClientUser user = clientUserService.getById(post.getUserId());
            if (ObjectUtil.isNotEmpty(user)) {
                result.setAvatar(user.getAvatar());
                result.setNickname(user.getNickname());
            }
        }
        result.setIsLiked(getLikedPostIds().contains(postId));
        return result;
    }

    @Override
    public List<ForumPostUserResult> getPostListByTitle(String title) {
        LambdaQueryWrapper<ForumPostUser> queryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(title)) {
            queryWrapper.like(ForumPostUser::getTitle, title);
        }

        List<ForumPostUser> postList = this.list(queryWrapper);
        if (CollUtil.isEmpty(postList)) {
            return new ArrayList<>();
        }

        Map<String, ClientUser> userMap = buildUserMap(postList);
        Set<String> likedPostIds = getLikedPostIds();

        List<ForumPostUserResult> resultList = new ArrayList<>();
        for (ForumPostUser post : postList) {
            ForumPostUserResult result = BeanUtil.copyProperties(post, ForumPostUserResult.class);
            ClientUser user = userMap.get(post.getUserId());
            if (user != null) {
                result.setAvatar(user.getAvatar());
                result.setNickname(user.getNickname());
            }
            result.setIsLiked(likedPostIds.contains(post.getPostId()));
            resultList.add(result);
        }
        return resultList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(ForumPostUserIdParam forumPostUserIdParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String postId = forumPostUserIdParam.getPostId();

        LambdaQueryWrapper<ClientRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientRelation::getObjectId, currentUserId)
                .eq(ClientRelation::getTargetId, postId)
                .eq(ClientRelation::getCategory, CATEGORY_FORUM_POST_LIKE);

        ClientRelation relation = clientRelationService.getOne(queryWrapper);
        ForumPostUser forumPostUser = this.getById(postId);
        if (ObjectUtil.isEmpty(forumPostUser)) {
            throw new CommonException("Post does not exist");
        }

        if (ObjectUtil.isNotEmpty(relation)) {
            clientRelationService.removeById(relation.getId());
            forumPostUser.setLikeCount(Math.max(0, ObjectUtil.defaultIfNull(forumPostUser.getLikeCount(), 0) - 1));
        } else {
            clientRelationService.saveRelationWithAppend(currentUserId, postId, CATEGORY_FORUM_POST_LIKE);
            forumPostUser.setLikeCount(ObjectUtil.defaultIfNull(forumPostUser.getLikeCount(), 0) + 1);
        }
        this.updateById(forumPostUser);
    }

    private Map<String, ClientUser> buildUserMap(List<ForumPostUser> postList) {
        Set<String> userIds = postList.stream().map(ForumPostUser::getUserId).collect(Collectors.toSet());
        Map<String, ClientUser> userMap = new HashMap<>();
        if (CollUtil.isNotEmpty(userIds)) {
            List<ClientUser> users = clientUserService.listByIds(userIds);
            if (CollUtil.isNotEmpty(users)) {
                userMap = users.stream().collect(Collectors.toMap(ClientUser::getId, Function.identity()));
            }
        }
        return userMap;
    }

    private Set<String> getLikedPostIds() {
        Set<String> likedPostIds = new HashSet<>();
        try {
            String currentUserId = StpClientUtil.getLoginIdAsString();
            if (ObjectUtil.isNotEmpty(currentUserId)) {
                List<ClientRelation> likeRelations = clientRelationService.list(new LambdaQueryWrapper<ClientRelation>()
                        .eq(ClientRelation::getObjectId, currentUserId)
                        .eq(ClientRelation::getCategory, CATEGORY_FORUM_POST_LIKE));
                likedPostIds = likeRelations.stream().map(ClientRelation::getTargetId).collect(Collectors.toSet());
            }
        } catch (Exception ignored) {
            // 未登录时不返回点赞状态
        }
        return likedPostIds;
    }
}
