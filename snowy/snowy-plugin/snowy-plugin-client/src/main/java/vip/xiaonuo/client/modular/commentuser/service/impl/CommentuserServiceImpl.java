/*
 * Copyright [2022] [https://www.xiaonuo.vip]
 *
 * Snowy采用APACHE LICENSE 2.0开源协议，您在使用过程中，需要注意以下几点：
 *
 * 1.请不要删除和修改根目录下的LICENSE文件。
 * 2.请不要删除和修改Snowy源码头部的版权声明。
 * 3.本项目代码可免费商业使用，商业使用请保留源码和相关描述文件的项目出处，作者声明等。
 * 4.分发源码时候，请注明软件出处 https://www.xiaonuo.vip
 * 5.不可二次分发开源参与同类竞品，如有想法可联系团队xiaonuobase@qq.com商议合作。
 * 6.若您的项目无法满足以上几点，需要更多功能代码，获取Snowy商业授权许可，请在官网购买授权，地址为 https://www.xiaonuo.vip
 */
package vip.xiaonuo.client.modular.commentuser.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.commentuser.entity.Commentuser;
import vip.xiaonuo.client.modular.commentuser.mapper.CommentuserMapper;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserAddParam;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserIdParam;
import vip.xiaonuo.client.modular.commentuser.result.CommentuserResult;
import vip.xiaonuo.client.modular.commentuser.service.CommentuserService;
import vip.xiaonuo.client.modular.metadatauser.entity.MetaDatauser;
import vip.xiaonuo.client.modular.metadatauser.mapper.MetaDatauserMapper;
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
 * API评论Service接口实现类
 *
 * @author TraeAI
 * @date 2026/02/02
 **/
@Service
public class CommentuserServiceImpl extends ServiceImpl<CommentuserMapper, Commentuser> implements CommentuserService {

    private static final int STATUS_NORMAL = 1;
    private static final int API_STATUS_ONLINE = 1;

    @Resource
    private ClientUserService clientUserService;

    @Resource
    private ClientRelationService clientRelationService;

    @Resource
    private MetaDatauserMapper metaDatauserMapper;

    @Override
    public List<CommentuserResult> list(String apiId) {
        // 1. 查询该API下的所有评论
        LambdaQueryWrapper<Commentuser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Commentuser::getApiId, apiId);
        queryWrapper.eq(Commentuser::getStatus, STATUS_NORMAL);
        // 按时间倒序
        queryWrapper.orderByDesc(Commentuser::getCreateTime);
        
        List<Commentuser> commentList = this.list(queryWrapper);
        
        if (CollectionUtil.isEmpty(commentList)) {
            return CollectionUtil.newArrayList();
        }

        // 2. 收集所有用户ID
        Set<String> userIds = commentList.stream()
                .map(Commentuser::getUserId)
                .filter(ObjectUtil::isNotEmpty)
                .collect(Collectors.toSet());


        // 3. 查询用户信息
        Map<String, ClientUser> userMap = null;
        if (CollectionUtil.isNotEmpty(userIds)) {
            List<ClientUser> clientUsers = clientUserService.list(new LambdaQueryWrapper<ClientUser>()
                    .in(ClientUser::getId, userIds)
                    .select(ClientUser::getId, ClientUser::getNickname, ClientUser::getAvatar));
            if (CollectionUtil.isNotEmpty(clientUsers)) {
                userMap = clientUsers.stream().collect(Collectors.toMap(ClientUser::getId, user -> user));
            }
        }

        // 4. 查询当前用户的点赞信息
        Set<String> likedCommentIds = new HashSet<>();
        try {
            String currentUserId = StpClientUtil.getLoginIdAsString();
            if (ObjectUtil.isNotEmpty(currentUserId)) {
                List<ClientRelation> likeRelations = clientRelationService.list(new LambdaQueryWrapper<ClientRelation>()
                        .eq(ClientRelation::getObjectId, currentUserId)
                        .eq(ClientRelation::getCategory, "COMMENT_LIKE"));
                likedCommentIds = likeRelations.stream()
                        .map(ClientRelation::getTargetId)
                        .collect(Collectors.toSet());
            }
        } catch (Exception ignored) {
            // 未登录或获取ID失败，忽略
        }

        // 5. 组装结果
        Map<String, ClientUser> finalUserMap = userMap;
        Set<String> finalLikedCommentIds = likedCommentIds;
        return commentList.stream().map(comment -> {
            CommentuserResult result = new CommentuserResult();
            result.setCommentId(comment.getCommentId());
            result.setApiId(comment.getApiId());
            result.setUserId(comment.getUserId());
            result.setParentId(comment.getParentId());
            result.setContent(comment.getContent());
            result.setCreateTime(comment.getCreateTime());
            result.setLikeCount(comment.getLikeCount());
            // 设置是否已点赞
            result.setIsLiked(finalLikedCommentIds.contains(comment.getCommentId()));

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
    public void add(CommentuserAddParam commentuserAddParam) {
        MetaDatauser metaDatauser = metaDatauserMapper.selectById(commentuserAddParam.getApiId());
        if (ObjectUtil.isEmpty(metaDatauser) || !ObjectUtil.equal(metaDatauser.getStatus(), API_STATUS_ONLINE)) {
            throw new CommonException("API does not exist or is not online");
        }

        Commentuser commentuser = new Commentuser();
        
        // 手动设置属性
        commentuser.setApiId(commentuserAddParam.getApiId());
        commentuser.setParentId(commentuserAddParam.getParentId());
        commentuser.setContent(commentuserAddParam.getContent());
        
        // 生成ID
        commentuser.setCommentId(IdUtil.getSnowflakeNextIdStr());
        // 设置创建时间
        commentuser.setCreateTime(new Date());
        // 获取当前登录用户ID
        commentuser.setUserId(StpClientUtil.getLoginIdAsString());
        // 初始点赞数
        commentuser.setLikeCount(0);
        commentuser.setStatus(STATUS_NORMAL);
        
        this.save(commentuser);
        this.baseMapper.increaseApiCommentCount(commentuserAddParam.getApiId());
    }

    @Override
    public void like(CommentuserIdParam commentuserIdParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String commentId = commentuserIdParam.getCommentId();
        String category = "COMMENT_LIKE";

        // 1. 查询是否已点赞
        LambdaQueryWrapper<ClientRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientRelation::getObjectId, currentUserId)
                .eq(ClientRelation::getTargetId, commentId)
                .eq(ClientRelation::getCategory, category);
        
        ClientRelation relation = clientRelationService.getOne(queryWrapper);
        Commentuser commentuser = this.getById(commentId);
        
        if (ObjectUtil.isEmpty(commentuser)) {
            return;
        }

        if (ObjectUtil.isNotEmpty(relation)) {
            // 2. 已点赞，则取消点赞
            clientRelationService.removeById(relation.getId());
            // 点赞数减1，最低为0
            int newLikeCount = Math.max(0, commentuser.getLikeCount() - 1);
            commentuser.setLikeCount(newLikeCount);
        } else {
            // 3. 未点赞，则点赞
            clientRelationService.saveRelationWithAppend(currentUserId, commentId, category);
            // 点赞数加1
            commentuser.setLikeCount(commentuser.getLikeCount() + 1);
        }
        
        this.updateById(commentuser);
    }
}
