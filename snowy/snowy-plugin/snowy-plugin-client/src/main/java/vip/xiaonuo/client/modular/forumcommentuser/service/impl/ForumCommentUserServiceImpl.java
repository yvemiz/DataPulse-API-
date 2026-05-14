package vip.xiaonuo.client.modular.forumcommentuser.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.forumcommentuser.entity.ForumCommentUser;
import vip.xiaonuo.client.modular.forumcommentuser.mapper.ForumCommentUserMapper;
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserAddParam;
import vip.xiaonuo.client.modular.forumcommentuser.param.ForumCommentUserIdParam;
import vip.xiaonuo.client.modular.forumcommentuser.result.ForumCommentUserResult;
import vip.xiaonuo.client.modular.forumcommentuser.service.ForumCommentUserService;
import vip.xiaonuo.client.modular.forumpostuser.entity.ForumPostUser;
import vip.xiaonuo.client.modular.forumpostuser.mapper.ForumPostUserMapper;
import vip.xiaonuo.client.modular.relation.entity.ClientRelation;
import vip.xiaonuo.client.modular.relation.service.ClientRelationService;
import vip.xiaonuo.client.modular.user.entity.ClientUser;
import vip.xiaonuo.client.modular.user.service.ClientUserService;
import vip.xiaonuo.common.exception.CommonException;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 论坛帖子评论 Service 实现
 */
@Service
public class ForumCommentUserServiceImpl extends ServiceImpl<ForumCommentUserMapper, ForumCommentUser> implements ForumCommentUserService {

    private static final int STATUS_NORMAL = 1;
    private static final int POST_STATUS_PUBLISHED = 1;
    private static final String CATEGORY_FORUM_COMMENT_LIKE = "FORUM_COMMENT_LIKE";

    @Resource
    private ClientUserService clientUserService;

    @Resource
    private ForumPostUserMapper forumPostUserMapper;

    @Resource
    private ClientRelationService clientRelationService;

    @Override
    public List<ForumCommentUserResult> list(String postId) {
        LambdaQueryWrapper<ForumCommentUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ForumCommentUser::getPostId, postId);
        queryWrapper.eq(ForumCommentUser::getStatus, STATUS_NORMAL);
        queryWrapper.orderByDesc(ForumCommentUser::getCreateTime);

        List<ForumCommentUser> commentList = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(commentList)) {
            return CollectionUtil.newArrayList();
        }

        Set<String> userIds = commentList.stream()
                .map(ForumCommentUser::getUserId)
                .filter(ObjectUtil::isNotEmpty)
                .collect(Collectors.toSet());

        Map<String, ClientUser> userMap = null;
        if (CollectionUtil.isNotEmpty(userIds)) {
            List<ClientUser> clientUsers = clientUserService.list(new LambdaQueryWrapper<ClientUser>()
                    .in(ClientUser::getId, userIds)
                    .select(ClientUser::getId, ClientUser::getNickname, ClientUser::getAvatar));
            if (CollectionUtil.isNotEmpty(clientUsers)) {
                userMap = clientUsers.stream().collect(Collectors.toMap(ClientUser::getId, user -> user));
            }
        }

        Set<String> likedCommentIds = new HashSet<>();
        try {
            String currentUserId = StpClientUtil.getLoginIdAsString();
            if (ObjectUtil.isNotEmpty(currentUserId)) {
                List<ClientRelation> likeRelations = clientRelationService.list(new LambdaQueryWrapper<ClientRelation>()
                        .eq(ClientRelation::getObjectId, currentUserId)
                        .eq(ClientRelation::getCategory, CATEGORY_FORUM_COMMENT_LIKE));
                likedCommentIds = likeRelations.stream()
                        .map(ClientRelation::getTargetId)
                        .collect(Collectors.toSet());
            }
        } catch (Exception ignored) {
            // 未登录时不返回点赞状态
        }

        Map<String, ClientUser> finalUserMap = userMap;
        Set<String> finalLikedCommentIds = likedCommentIds;
        return commentList.stream().map(comment -> {
            ForumCommentUserResult result = new ForumCommentUserResult();
            result.setCommentId(comment.getCommentId());
            result.setPostId(comment.getPostId());
            result.setUserId(comment.getUserId());
            result.setParentId(comment.getParentId());
            result.setContent(comment.getContent());
            result.setLikeCount(comment.getLikeCount());
            result.setIsLiked(finalLikedCommentIds.contains(comment.getCommentId()));
            result.setCreateTime(comment.getCreateTime());

            if (finalUserMap != null && finalUserMap.containsKey(comment.getUserId())) {
                ClientUser clientUser = finalUserMap.get(comment.getUserId());
                result.setNickname(clientUser.getNickname());
                result.setAvatar(clientUser.getAvatar());
            }
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ForumCommentUserAddParam forumCommentUserAddParam) {
        ForumPostUser forumPostUser = forumPostUserMapper.selectById(forumCommentUserAddParam.getPostId());
        if (ObjectUtil.isEmpty(forumPostUser) || !ObjectUtil.equal(forumPostUser.getStatus(), POST_STATUS_PUBLISHED)) {
            throw new CommonException("Post does not exist or is not published");
        }

        ForumCommentUser forumCommentUser = new ForumCommentUser();
        forumCommentUser.setCommentId(IdUtil.getSnowflakeNextIdStr());
        forumCommentUser.setPostId(forumCommentUserAddParam.getPostId());
        forumCommentUser.setUserId(StpClientUtil.getLoginIdAsString());
        forumCommentUser.setParentId(forumCommentUserAddParam.getParentId());
        forumCommentUser.setContent(forumCommentUserAddParam.getContent());
        forumCommentUser.setLikeCount(0);
        forumCommentUser.setCreateTime(new Date());
        forumCommentUser.setStatus(STATUS_NORMAL);
        this.save(forumCommentUser);
        this.baseMapper.increasePostCommentCount(forumCommentUserAddParam.getPostId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(ForumCommentUserIdParam forumCommentUserIdParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String commentId = forumCommentUserIdParam.getCommentId();

        LambdaQueryWrapper<ClientRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientRelation::getObjectId, currentUserId)
                .eq(ClientRelation::getTargetId, commentId)
                .eq(ClientRelation::getCategory, CATEGORY_FORUM_COMMENT_LIKE);

        ClientRelation relation = clientRelationService.getOne(queryWrapper);
        ForumCommentUser forumCommentUser = this.getById(commentId);
        if (ObjectUtil.isEmpty(forumCommentUser) || !ObjectUtil.equal(forumCommentUser.getStatus(), STATUS_NORMAL)) {
            throw new CommonException("Comment does not exist");
        }

        if (ObjectUtil.isNotEmpty(relation)) {
            clientRelationService.removeById(relation.getId());
            forumCommentUser.setLikeCount(Math.max(0, ObjectUtil.defaultIfNull(forumCommentUser.getLikeCount(), 0) - 1));
        } else {
            clientRelationService.saveRelationWithAppend(currentUserId, commentId, CATEGORY_FORUM_COMMENT_LIKE);
            forumCommentUser.setLikeCount(ObjectUtil.defaultIfNull(forumCommentUser.getLikeCount(), 0) + 1);
        }
        this.updateById(forumCommentUser);
    }
}
