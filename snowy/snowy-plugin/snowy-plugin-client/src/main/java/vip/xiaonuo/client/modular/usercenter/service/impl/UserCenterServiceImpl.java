package vip.xiaonuo.client.modular.usercenter.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.publishuser.entity.PublishMetadata;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishMetadataMapper;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishUserMapper;
import vip.xiaonuo.client.modular.user.entity.ClientUser;
import vip.xiaonuo.client.modular.user.mapper.ClientUserMapper;
import vip.xiaonuo.client.modular.user.service.ClientUserService;
import vip.xiaonuo.client.modular.usercenter.entity.UserCenterApiComment;
import vip.xiaonuo.client.modular.usercenter.entity.UserCenterApiSubscribe;
import vip.xiaonuo.client.modular.usercenter.entity.UserCenterForumComment;
import vip.xiaonuo.client.modular.usercenter.entity.UserCenterForumPost;
import vip.xiaonuo.client.modular.usercenter.mapper.UserCenterApiCommentMapper;
import vip.xiaonuo.client.modular.usercenter.mapper.UserCenterApiSubscribeMapper;
import vip.xiaonuo.client.modular.usercenter.mapper.UserCenterForumCommentMapper;
import vip.xiaonuo.client.modular.usercenter.mapper.UserCenterForumPostMapper;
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
import vip.xiaonuo.common.exception.CommonException;
import vip.xiaonuo.common.util.CommonCryptogramUtil;
import vip.xiaonuo.common.util.CommonEmailUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserCenterServiceImpl implements UserCenterService {

    private static final int PUBLISH_TYPE_API = 1;
    private static final int PUBLISH_TYPE_POST = 2;
    private static final int COMMENT_TYPE_API = 1;
    private static final int COMMENT_TYPE_POST = 2;
    private static final int API_STATUS_PENDING = 0;
    private static final int API_STATUS_ONLINE = 1;
    private static final int API_STATUS_OFFLINE = 2;
    private static final int FREE_FLAG_PAID = 0;
    private static final int FREE_FLAG_FREE = 1;
    private static final int POST_STATUS_PENDING = 0;
    private static final int POST_STATUS_ONLINE = 1;
    private static final int POST_STATUS_OFFLINE = 2;
    private static final int AUDIT_STATUS_PENDING = 0;

    @Resource
    private ClientUserService clientUserService;

    @Resource
    private ClientUserMapper clientUserMapper;

    @Resource
    private PublishUserMapper publishUserMapper;

    @Resource
    private PublishMetadataMapper publishMetadataMapper;

    @Resource
    private UserCenterForumPostMapper userCenterForumPostMapper;

    @Resource
    private UserCenterApiSubscribeMapper userCenterApiSubscribeMapper;

    @Resource
    private UserCenterApiCommentMapper userCenterApiCommentMapper;

    @Resource
    private UserCenterForumCommentMapper userCenterForumCommentMapper;

    @Override
    public UserCenterProfileResult profile() {
        ClientUser clientUser = clientUserService.queryEntity(StpClientUtil.getLoginIdAsString());
        UserCenterProfileResult result = new UserCenterProfileResult();
        result.setUserId(clientUser.getId());
        result.setAccount(clientUser.getAccount());
        result.setName(clientUser.getName());
        result.setNickname(clientUser.getNickname());
        result.setAvatar(clientUser.getAvatar());
        result.setSignature(clientUser.getSignature());
        result.setGender(clientUser.getGender());
        result.setPhone(clientUser.getPhone());
        result.setEmail(clientUser.getEmail());
        result.setCollege(clientUser.getCollege());
        result.setEducation(clientUser.getEducation());
        result.setCreateTime(clientUser.getCreateTime());
        return result;
    }

    @Override
    public void updateProfile(UserCenterProfileUpdateParam userCenterProfileUpdateParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        ClientUser currentUser = clientUserService.queryEntity(currentUserId);

        if (StrUtil.isNotBlank(userCenterProfileUpdateParam.getPhone())) {
            if (!PhoneUtil.isMobile(userCenterProfileUpdateParam.getPhone())) {
                throw new CommonException("手机号格式错误");
            }
            String encryptPhone = CommonCryptogramUtil.doSm4CbcEncrypt(userCenterProfileUpdateParam.getPhone());
            if (!StrUtil.equals(currentUser.getPhone(), userCenterProfileUpdateParam.getPhone())
                    && clientUserMapper.selectCount(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getPhone, encryptPhone)
                    .ne(ClientUser::getId, currentUserId)) > 0) {
                throw new CommonException("手机号已被占用");
            }
        }

        if (StrUtil.isNotBlank(userCenterProfileUpdateParam.getEmail())) {
            if (CommonEmailUtil.isNotEmail(userCenterProfileUpdateParam.getEmail())) {
                throw new CommonException("邮箱格式错误");
            }
            if (!StrUtil.equals(currentUser.getEmail(), userCenterProfileUpdateParam.getEmail())
                    && clientUserMapper.selectCount(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getEmail, userCenterProfileUpdateParam.getEmail())
                    .ne(ClientUser::getId, currentUserId)) > 0) {
                throw new CommonException("邮箱已被占用");
            }
        }

        LambdaUpdateWrapper<ClientUser> updateWrapper = new LambdaUpdateWrapper<ClientUser>()
                .eq(ClientUser::getId, currentUserId);
        boolean hasUpdate = false;

        if (userCenterProfileUpdateParam.getNickname() != null) {
            updateWrapper.set(ClientUser::getNickname, userCenterProfileUpdateParam.getNickname());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getAvatar() != null) {
            updateWrapper.set(ClientUser::getAvatar, userCenterProfileUpdateParam.getAvatar());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getSignature() != null) {
            updateWrapper.set(ClientUser::getSignature, userCenterProfileUpdateParam.getSignature());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getGender() != null) {
            updateWrapper.set(ClientUser::getGender, userCenterProfileUpdateParam.getGender());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getPhone() != null) {
            updateWrapper.set(ClientUser::getPhone, StrUtil.isBlank(userCenterProfileUpdateParam.getPhone())
                    ? null : CommonCryptogramUtil.doSm4CbcEncrypt(userCenterProfileUpdateParam.getPhone()));
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getEmail() != null) {
            updateWrapper.set(ClientUser::getEmail, userCenterProfileUpdateParam.getEmail());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getCollege() != null) {
            updateWrapper.set(ClientUser::getCollege, userCenterProfileUpdateParam.getCollege());
            hasUpdate = true;
        }
        if (userCenterProfileUpdateParam.getEducation() != null) {
            updateWrapper.set(ClientUser::getEducation, userCenterProfileUpdateParam.getEducation());
            hasUpdate = true;
        }
        if (!hasUpdate) {
            return;
        }
        clientUserMapper.update(null, updateWrapper);
    }

    @Override
    public UserCenterStatResult stat() {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        UserCenterStatResult result = new UserCenterStatResult();
        result.setApiCount(publishUserMapper.selectCount(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API)));
        result.setPostCount(publishUserMapper.selectCount(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_POST)));
        result.setSubscribeCount(userCenterApiSubscribeMapper.selectCount(new LambdaQueryWrapper<UserCenterApiSubscribe>()
                .eq(UserCenterApiSubscribe::getUserId, currentUserId)
                .eq(UserCenterApiSubscribe::getStatus, 1)));
        long apiCommentCount = userCenterApiCommentMapper.selectCount(new LambdaQueryWrapper<UserCenterApiComment>()
                .eq(UserCenterApiComment::getUserId, currentUserId));
        long forumCommentCount = userCenterForumCommentMapper.selectCount(new LambdaQueryWrapper<UserCenterForumComment>()
                .eq(UserCenterForumComment::getUserId, currentUserId));
        result.setCommentCount(apiCommentCount + forumCommentCount);
        return result;
    }

    @Override
    public List<UserCenterMyApiResult> myApiList(UserCenterMyApiQueryParam userCenterMyApiQueryParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        List<PublishUser> publishList = publishUserMapper.selectList(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API)
                .orderByDesc(PublishUser::getCreateTime));
        if (CollUtil.isEmpty(publishList)) {
            return new ArrayList<>();
        }

        Map<String, PublishMetadata> metadataMap = publishMetadataMapper.selectList(new LambdaQueryWrapper<PublishMetadata>()
                        .in(PublishMetadata::getApiId, publishList.stream().map(PublishUser::getRelatedId).collect(Collectors.toSet())))
                .stream().collect(Collectors.toMap(PublishMetadata::getApiId, Function.identity()));

        return publishList.stream().map(publish -> {
            PublishMetadata metadata = metadataMap.get(publish.getRelatedId());
            if (metadata == null) {
                return null;
            }
            return buildMyApiResult(publish, metadata);
        }).filter(ObjectUtil::isNotNull).filter(result -> {
            boolean match = true;
            if (StrUtil.isNotBlank(userCenterMyApiQueryParam.getKeyword())) {
                match = StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getApiName()), userCenterMyApiQueryParam.getKeyword())
                        || StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getShortDesc()), userCenterMyApiQueryParam.getKeyword());
            }
            if (match && userCenterMyApiQueryParam.getStatus() != null) {
                match = ObjectUtil.equal(result.getStatus(), userCenterMyApiQueryParam.getStatus());
            }
            if (match && userCenterMyApiQueryParam.getAuditStatus() != null) {
                match = ObjectUtil.equal(result.getAuditStatus(), userCenterMyApiQueryParam.getAuditStatus());
            }
            return match;
        }).collect(Collectors.toList());
    }

    @Override
    public UserCenterMyApiResult myApiDetail(UserCenterMyApiIdParam userCenterMyApiIdParam) {
        PublishUser publishUser = queryMyApiPublish(userCenterMyApiIdParam.getApiId());
        PublishMetadata metadata = publishMetadataMapper.selectById(publishUser.getRelatedId());
        if (ObjectUtil.isEmpty(metadata)) {
            throw new CommonException("API does not exist");
        }
        return buildMyApiResult(publishUser, metadata);
    }

    @Override
    public void updateMyApi(UserCenterMyApiUpdateParam userCenterMyApiUpdateParam) {
        PublishUser publishUser = queryMyApiPublish(userCenterMyApiUpdateParam.getApiId());
        PublishMetadata metadata = publishMetadataMapper.selectById(publishUser.getRelatedId());
        if (ObjectUtil.isEmpty(metadata)) {
            throw new CommonException("API does not exist");
        }

        Integer finalFreeFlag = userCenterMyApiUpdateParam.getFreeFlag() != null
                ? userCenterMyApiUpdateParam.getFreeFlag() : metadata.getFreeFlag();
        BigDecimal finalPrice = userCenterMyApiUpdateParam.getPrice() != null
                ? userCenterMyApiUpdateParam.getPrice() : metadata.getPrice();
        validatePrice(finalFreeFlag, finalPrice);

        LambdaUpdateWrapper<PublishMetadata> updateWrapper = new LambdaUpdateWrapper<PublishMetadata>()
                .eq(PublishMetadata::getApiId, userCenterMyApiUpdateParam.getApiId())
                .set(PublishMetadata::getUpdateTime, new Date());
        boolean hasUpdate = false;

        if (userCenterMyApiUpdateParam.getApiName() != null) {
            updateWrapper.set(PublishMetadata::getApiName, userCenterMyApiUpdateParam.getApiName());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getCategoryId() != null) {
            updateWrapper.set(PublishMetadata::getCategoryId, userCenterMyApiUpdateParam.getCategoryId());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getImg() != null) {
            updateWrapper.set(PublishMetadata::getImg, userCenterMyApiUpdateParam.getImg());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getDescription() != null) {
            updateWrapper.set(PublishMetadata::getDescription, userCenterMyApiUpdateParam.getDescription());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getShortDesc() != null) {
            updateWrapper.set(PublishMetadata::getShortDesc, userCenterMyApiUpdateParam.getShortDesc());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getScenarios() != null) {
            updateWrapper.set(PublishMetadata::getScenarios, userCenterMyApiUpdateParam.getScenarios());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getCallUrl() != null) {
            updateWrapper.set(PublishMetadata::getCallUrl, userCenterMyApiUpdateParam.getCallUrl());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getRequestMethod() != null) {
            updateWrapper.set(PublishMetadata::getRequestMethod, userCenterMyApiUpdateParam.getRequestMethod());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getResponseType() != null) {
            updateWrapper.set(PublishMetadata::getResponseType, userCenterMyApiUpdateParam.getResponseType());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getRequestHeaders() != null) {
            updateWrapper.set(PublishMetadata::getRequestHeaders, userCenterMyApiUpdateParam.getRequestHeaders());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getRequestParams() != null) {
            updateWrapper.set(PublishMetadata::getRequestParams, userCenterMyApiUpdateParam.getRequestParams());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getTags() != null) {
            updateWrapper.set(PublishMetadata::getTags, userCenterMyApiUpdateParam.getTags());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getParams() != null) {
            updateWrapper.set(PublishMetadata::getParams, userCenterMyApiUpdateParam.getParams());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getFreeFlag() != null) {
            updateWrapper.set(PublishMetadata::getFreeFlag, userCenterMyApiUpdateParam.getFreeFlag());
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getPrice() != null) {
            updateWrapper.set(PublishMetadata::getPrice, normalizePrice(userCenterMyApiUpdateParam.getPrice()));
            hasUpdate = true;
        }
        if (userCenterMyApiUpdateParam.getExtInfo() != null) {
            updateWrapper.set(PublishMetadata::getExtInfo, userCenterMyApiUpdateParam.getExtInfo());
            hasUpdate = true;
        }

        if (hasUpdate) {
            publishMetadataMapper.update(null, updateWrapper);
        }
    }

    @Override
    public void onlineMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam) {
        updateMyApiStatus(userCenterMyApiIdParam.getApiId(), API_STATUS_ONLINE);
    }

    @Override
    public void offlineMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam) {
        updateMyApiStatus(userCenterMyApiIdParam.getApiId(), API_STATUS_OFFLINE);
    }

    @Override
    public void resubmitMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam) {
        PublishUser publishUser = queryMyApiPublish(userCenterMyApiIdParam.getApiId());
        publishUserMapper.update(null, new LambdaUpdateWrapper<PublishUser>()
                .eq(PublishUser::getPublishId, publishUser.getPublishId())
                .set(PublishUser::getAuditStatus, AUDIT_STATUS_PENDING)
                .set(PublishUser::getAuditOpinion, null));
        publishMetadataMapper.update(null, new LambdaUpdateWrapper<PublishMetadata>()
                .eq(PublishMetadata::getApiId, userCenterMyApiIdParam.getApiId())
                .set(PublishMetadata::getStatus, API_STATUS_PENDING)
                .set(PublishMetadata::getUpdateTime, new Date()));
    }

    @Override
    public List<UserCenterMyPostResult> myPostList(UserCenterMyPostQueryParam userCenterMyPostQueryParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        List<PublishUser> publishList = publishUserMapper.selectList(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_POST)
                .orderByDesc(PublishUser::getCreateTime));
        if (CollUtil.isEmpty(publishList)) {
            return new ArrayList<>();
        }

        Map<String, UserCenterForumPost> postMap = userCenterForumPostMapper.selectList(new LambdaQueryWrapper<UserCenterForumPost>()
                        .in(UserCenterForumPost::getPostId, publishList.stream().map(PublishUser::getRelatedId).collect(Collectors.toSet())))
                .stream().collect(Collectors.toMap(UserCenterForumPost::getPostId, Function.identity()));

        return publishList.stream().map(publish -> {
            UserCenterForumPost post = postMap.get(publish.getRelatedId());
            if (post == null) {
                return null;
            }
            return buildMyPostResult(publish, post);
        }).filter(ObjectUtil::isNotNull).filter(result -> {
            boolean match = true;
            if (StrUtil.isNotBlank(userCenterMyPostQueryParam.getKeyword())) {
                match = StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getTitle()), userCenterMyPostQueryParam.getKeyword())
                        || StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getPostIntro()), userCenterMyPostQueryParam.getKeyword());
            }
            if (match && userCenterMyPostQueryParam.getStatus() != null) {
                match = ObjectUtil.equal(result.getStatus(), userCenterMyPostQueryParam.getStatus());
            }
            if (match && userCenterMyPostQueryParam.getAuditStatus() != null) {
                match = ObjectUtil.equal(result.getAuditStatus(), userCenterMyPostQueryParam.getAuditStatus());
            }
            return match;
        }).collect(Collectors.toList());
    }

    @Override
    public UserCenterMyPostResult myPostDetail(String postId) {
        PublishUser publishUser = queryMyPostPublish(postId);
        UserCenterForumPost post = userCenterForumPostMapper.selectById(postId);
        if (ObjectUtil.isEmpty(post)) {
            throw new CommonException("Post does not exist");
        }
        return buildMyPostResult(publishUser, post);
    }

    @Override
    public void updateMyPost(UserCenterMyPostUpdateParam userCenterMyPostUpdateParam) {
        queryMyPostPublish(userCenterMyPostUpdateParam.getPostId());

        LambdaUpdateWrapper<UserCenterForumPost> updateWrapper = new LambdaUpdateWrapper<UserCenterForumPost>()
                .eq(UserCenterForumPost::getPostId, userCenterMyPostUpdateParam.getPostId())
                .set(UserCenterForumPost::getUpdateTime, new Date());
        boolean hasUpdate = false;

        if (userCenterMyPostUpdateParam.getCategoryId() != null) {
            updateWrapper.set(UserCenterForumPost::getCategoryId, userCenterMyPostUpdateParam.getCategoryId());
            hasUpdate = true;
        }
        if (userCenterMyPostUpdateParam.getTitle() != null) {
            updateWrapper.set(UserCenterForumPost::getTitle, userCenterMyPostUpdateParam.getTitle());
            hasUpdate = true;
        }
        if (userCenterMyPostUpdateParam.getContent() != null) {
            updateWrapper.set(UserCenterForumPost::getContent, userCenterMyPostUpdateParam.getContent());
            hasUpdate = true;
        }
        if (userCenterMyPostUpdateParam.getPostImg() != null) {
            updateWrapper.set(UserCenterForumPost::getPostImg, userCenterMyPostUpdateParam.getPostImg());
            hasUpdate = true;
        }
        if (userCenterMyPostUpdateParam.getPostIntro() != null) {
            updateWrapper.set(UserCenterForumPost::getPostIntro, userCenterMyPostUpdateParam.getPostIntro());
            hasUpdate = true;
        }

        if (hasUpdate) {
            userCenterForumPostMapper.update(null, updateWrapper);
        }
    }

    @Override
    public void onlineMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam) {
        updateMyPostStatus(userCenterMyPostIdParam.getPostId(), POST_STATUS_ONLINE);
    }

    @Override
    public void offlineMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam) {
        updateMyPostStatus(userCenterMyPostIdParam.getPostId(), POST_STATUS_OFFLINE);
    }

    @Override
    public void resubmitMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam) {
        PublishUser publishUser = queryMyPostPublish(userCenterMyPostIdParam.getPostId());
        publishUserMapper.update(null, new LambdaUpdateWrapper<PublishUser>()
                .eq(PublishUser::getPublishId, publishUser.getPublishId())
                .set(PublishUser::getAuditStatus, AUDIT_STATUS_PENDING)
                .set(PublishUser::getAuditOpinion, null));
        userCenterForumPostMapper.update(null, new LambdaUpdateWrapper<UserCenterForumPost>()
                .eq(UserCenterForumPost::getPostId, userCenterMyPostIdParam.getPostId())
                .set(UserCenterForumPost::getStatus, POST_STATUS_PENDING)
                .set(UserCenterForumPost::getUpdateTime, new Date()));
    }

    @Override
    public List<UserCenterMySubscribeResult> mySubscribeList(UserCenterMySubscribeQueryParam userCenterMySubscribeQueryParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        List<UserCenterApiSubscribe> subscribeList = userCenterApiSubscribeMapper.selectList(new LambdaQueryWrapper<UserCenterApiSubscribe>()
                .eq(UserCenterApiSubscribe::getUserId, currentUserId)
                .orderByDesc(UserCenterApiSubscribe::getSubscribeTime));
        if (CollUtil.isEmpty(subscribeList)) {
            return new ArrayList<>();
        }

        Map<String, PublishMetadata> metadataMap = publishMetadataMapper.selectList(new LambdaQueryWrapper<PublishMetadata>()
                        .in(PublishMetadata::getApiId, subscribeList.stream().map(UserCenterApiSubscribe::getApiId).collect(Collectors.toSet())))
                .stream().collect(Collectors.toMap(PublishMetadata::getApiId, Function.identity()));

        return subscribeList.stream().map(subscribe -> {
            PublishMetadata metadata = metadataMap.get(subscribe.getApiId());
            if (metadata == null) {
                return null;
            }
            UserCenterMySubscribeResult result = new UserCenterMySubscribeResult();
            result.setSubscribeId(subscribe.getSubscribeId());
            result.setApiId(subscribe.getApiId());
            result.setApiName(metadata.getApiName());
            result.setImg(metadata.getImg());
            result.setShortDesc(metadata.getShortDesc());
            result.setSubscribeTime(subscribe.getSubscribeTime());
            result.setExpireTime(subscribe.getExpireTime());
            result.setStatus(subscribe.getStatus());
            return result;
        }).filter(ObjectUtil::isNotNull).filter(result -> {
            boolean match = true;
            if (StrUtil.isNotBlank(userCenterMySubscribeQueryParam.getKeyword())) {
                match = StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getApiName()), userCenterMySubscribeQueryParam.getKeyword())
                        || StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getShortDesc()), userCenterMySubscribeQueryParam.getKeyword());
            }
            if (match && userCenterMySubscribeQueryParam.getStatus() != null) {
                match = ObjectUtil.equal(result.getStatus(), userCenterMySubscribeQueryParam.getStatus());
            }
            return match;
        }).collect(Collectors.toList());
    }

    @Override
    public List<UserCenterMyCommentResult> myCommentList(UserCenterMyCommentQueryParam userCenterMyCommentQueryParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        List<UserCenterMyCommentResult> resultList = new ArrayList<>();

        if (!ObjectUtil.equal(userCenterMyCommentQueryParam.getType(), COMMENT_TYPE_POST)) {
            List<UserCenterApiComment> apiCommentList = userCenterApiCommentMapper.selectList(new LambdaQueryWrapper<UserCenterApiComment>()
                    .eq(UserCenterApiComment::getUserId, currentUserId)
                    .orderByDesc(UserCenterApiComment::getCreateTime));
            if (CollUtil.isNotEmpty(apiCommentList)) {
                Map<String, PublishMetadata> metadataMap = publishMetadataMapper.selectList(new LambdaQueryWrapper<PublishMetadata>()
                                .in(PublishMetadata::getApiId, apiCommentList.stream().map(UserCenterApiComment::getApiId).collect(Collectors.toSet())))
                        .stream().collect(Collectors.toMap(PublishMetadata::getApiId, Function.identity()));
                apiCommentList.forEach(comment -> {
                    UserCenterMyCommentResult result = new UserCenterMyCommentResult();
                    result.setCommentId(comment.getCommentId());
                    result.setType(COMMENT_TYPE_API);
                    result.setTargetId(comment.getApiId());
                    result.setTargetTitle(metadataMap.containsKey(comment.getApiId()) ? metadataMap.get(comment.getApiId()).getApiName() : null);
                    result.setContent(comment.getContent());
                    result.setStatus(comment.getStatus());
                    result.setLikeCount(comment.getLikeCount());
                    result.setCreateTime(comment.getCreateTime());
                    resultList.add(result);
                });
            }
        }

        if (!ObjectUtil.equal(userCenterMyCommentQueryParam.getType(), COMMENT_TYPE_API)) {
            List<UserCenterForumComment> forumCommentList = userCenterForumCommentMapper.selectList(new LambdaQueryWrapper<UserCenterForumComment>()
                    .eq(UserCenterForumComment::getUserId, currentUserId)
                    .orderByDesc(UserCenterForumComment::getCreateTime));
            if (CollUtil.isNotEmpty(forumCommentList)) {
                Map<String, UserCenterForumPost> postMap = userCenterForumPostMapper.selectList(new LambdaQueryWrapper<UserCenterForumPost>()
                                .in(UserCenterForumPost::getPostId, forumCommentList.stream().map(UserCenterForumComment::getPostId).collect(Collectors.toSet())))
                        .stream().collect(Collectors.toMap(UserCenterForumPost::getPostId, Function.identity()));
                forumCommentList.forEach(comment -> {
                    UserCenterMyCommentResult result = new UserCenterMyCommentResult();
                    result.setCommentId(comment.getCommentId());
                    result.setType(COMMENT_TYPE_POST);
                    result.setTargetId(comment.getPostId());
                    result.setTargetTitle(postMap.containsKey(comment.getPostId()) ? postMap.get(comment.getPostId()).getTitle() : null);
                    result.setContent(comment.getContent());
                    result.setStatus(comment.getStatus());
                    result.setLikeCount(comment.getLikeCount());
                    result.setCreateTime(comment.getCreateTime());
                    resultList.add(result);
                });
            }
        }

        return resultList.stream().filter(result -> {
            if (StrUtil.isBlank(userCenterMyCommentQueryParam.getKeyword())) {
                return true;
            }
            return StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getContent()), userCenterMyCommentQueryParam.getKeyword())
                    || StrUtil.containsIgnoreCase(StrUtil.nullToEmpty(result.getTargetTitle()), userCenterMyCommentQueryParam.getKeyword());
        }).sorted(Comparator.comparing(UserCenterMyCommentResult::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder()))).collect(Collectors.toList());
    }

    private PublishUser queryMyApiPublish(String apiId) {
        PublishUser publishUser = publishUserMapper.selectOne(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, StpClientUtil.getLoginIdAsString())
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API)
                .eq(PublishUser::getRelatedId, apiId)
                .last("LIMIT 1"));
        if (ObjectUtil.isEmpty(publishUser)) {
            throw new CommonException("API does not exist or has no permission");
        }
        return publishUser;
    }

    private PublishUser queryMyPostPublish(String postId) {
        PublishUser publishUser = publishUserMapper.selectOne(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, StpClientUtil.getLoginIdAsString())
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_POST)
                .eq(PublishUser::getRelatedId, postId)
                .last("LIMIT 1"));
        if (ObjectUtil.isEmpty(publishUser)) {
            throw new CommonException("Post does not exist or has no permission");
        }
        return publishUser;
    }

    private UserCenterMyApiResult buildMyApiResult(PublishUser publish, PublishMetadata metadata) {
        UserCenterMyApiResult result = new UserCenterMyApiResult();
        result.setApiId(metadata.getApiId());
        result.setApiName(metadata.getApiName());
        result.setImg(metadata.getImg());
        result.setShortDesc(metadata.getShortDesc());
        result.setCategoryId(metadata.getCategoryId());
        result.setDescription(metadata.getDescription());
        result.setScenarios(metadata.getScenarios());
        result.setCallUrl(metadata.getCallUrl());
        result.setRequestMethod(metadata.getRequestMethod());
        result.setResponseType(metadata.getResponseType());
        result.setRequestHeaders(metadata.getRequestHeaders());
        result.setRequestParams(metadata.getRequestParams());
        result.setTags(metadata.getTags());
        result.setParams(metadata.getParams());
        result.setFreeFlag(metadata.getFreeFlag());
        result.setExtInfo(metadata.getExtInfo());
        result.setStatus(metadata.getStatus());
        result.setPublishId(publish.getPublishId());
        result.setAuditStatus(publish.getAuditStatus());
        result.setAuditOpinion(publish.getAuditOpinion());
        result.setSubscribeCount(metadata.getSubscribeCount());
        result.setCallCount(metadata.getCallCount());
        result.setCommentCount(metadata.getCommentCount());
        result.setPrice(metadata.getPrice());
        result.setCreateTime(metadata.getCreateTime());
        result.setUpdateTime(metadata.getUpdateTime());
        return result;
    }

    private UserCenterMyPostResult buildMyPostResult(PublishUser publish, UserCenterForumPost post) {
        UserCenterMyPostResult result = new UserCenterMyPostResult();
        result.setPostId(post.getPostId());
        result.setTitle(post.getTitle());
        result.setPostImg(post.getPostImg());
        result.setPostIntro(post.getPostIntro());
        result.setCategoryId(post.getCategoryId());
        result.setContent(post.getContent());
        result.setStatus(post.getStatus());
        result.setPublishId(publish.getPublishId());
        result.setAuditStatus(publish.getAuditStatus());
        result.setAuditOpinion(publish.getAuditOpinion());
        result.setViewCount(post.getViewCount());
        result.setLikeCount(post.getLikeCount());
        result.setCommentCount(post.getCommentCount());
        result.setCreateTime(post.getCreateTime());
        result.setUpdateTime(post.getUpdateTime());
        return result;
    }

    private void updateMyApiStatus(String apiId, Integer status) {
        queryMyApiPublish(apiId);
        publishMetadataMapper.update(null, new LambdaUpdateWrapper<PublishMetadata>()
                .eq(PublishMetadata::getApiId, apiId)
                .set(PublishMetadata::getStatus, status)
                .set(PublishMetadata::getUpdateTime, new Date()));
    }

    private void validatePrice(Integer freeFlag, BigDecimal price) {
        if (ObjectUtil.isEmpty(freeFlag) || price == null) {
            throw new CommonException("freeFlag and price cannot be null");
        }
        if (ObjectUtil.equal(freeFlag, FREE_FLAG_FREE) && price.compareTo(BigDecimal.ZERO) != 0) {
            throw new CommonException("Free API price must be 0");
        }
        if (ObjectUtil.equal(freeFlag, FREE_FLAG_PAID) && price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("Paid API price must be greater than 0");
        }
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        return price == null ? BigDecimal.ZERO : price;
    }

    private void updateMyPostStatus(String postId, Integer status) {
        queryMyPostPublish(postId);
        userCenterForumPostMapper.update(null, new LambdaUpdateWrapper<UserCenterForumPost>()
                .eq(UserCenterForumPost::getPostId, postId)
                .set(UserCenterForumPost::getStatus, status)
                .set(UserCenterForumPost::getUpdateTime, new Date()));
    }
}
