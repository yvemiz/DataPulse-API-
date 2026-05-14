package vip.xiaonuo.client.modular.subscribeuser.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.behavior.service.ApiUserBehaviorService;
import vip.xiaonuo.client.modular.publishuser.entity.PublishMetadata;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishMetadataMapper;
import vip.xiaonuo.client.modular.subscribeuser.entity.SubscribeUser;
import vip.xiaonuo.client.modular.subscribeuser.mapper.SubscribeUserMapper;
import vip.xiaonuo.client.modular.subscribeuser.param.SubscribeUserApiIdParam;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserResult;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserStatusResult;
import vip.xiaonuo.client.modular.subscribeuser.service.SubscribeUserService;
import vip.xiaonuo.common.exception.CommonException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SubscribeUserServiceImpl extends ServiceImpl<SubscribeUserMapper, SubscribeUser> implements SubscribeUserService {

    private static final int STATUS_EXPIRED = 0;
    private static final int STATUS_VALID = 1;
    private static final int API_STATUS_ONLINE = 1;
    private static final int FREE_FLAG_FREE = 1;
    private static final int BEHAVIOR_TYPE_SUBSCRIBE_API = 3;
    private static final String DEFAULT_EXPIRE_TIME = "2099-12-31 23:59:59";
    private static final String BEHAVIOR_CONTENT_SUBSCRIBE_API = "subscribe API";

    @Resource
    private PublishMetadataMapper publishMetadataMapper;

    @Resource(name = "clientApiUserBehaviorService")
    private ApiUserBehaviorService apiUserBehaviorService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void subscribe(SubscribeUserApiIdParam subscribeUserApiIdParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String apiId = subscribeUserApiIdParam.getApiId();
        checkApiExists(apiId);

        SubscribeUser subscribeUser = getByUserAndApi(currentUserId, apiId);
        if (ObjectUtil.isNotEmpty(subscribeUser)) {
            if (ObjectUtil.equal(subscribeUser.getStatus(), STATUS_VALID)) {
                return;
            }
            subscribeUser.setStatus(STATUS_VALID);
            subscribeUser.setSubscribeTime(new Date());
            subscribeUser.setExpireTime(DateUtil.parse(DEFAULT_EXPIRE_TIME));
            this.updateById(subscribeUser);
            this.baseMapper.increaseSubscribeCount(apiId);
            recordSubscribeBehavior(currentUserId, apiId);
            return;
        }

        SubscribeUser newSubscribeUser = new SubscribeUser();
        newSubscribeUser.setSubscribeId(IdUtil.getSnowflakeNextIdStr());
        newSubscribeUser.setUserId(currentUserId);
        newSubscribeUser.setApiId(apiId);
        newSubscribeUser.setSubscribeTime(new Date());
        newSubscribeUser.setExpireTime(DateUtil.parse(DEFAULT_EXPIRE_TIME));
        newSubscribeUser.setStatus(STATUS_VALID);
        this.save(newSubscribeUser);
        this.baseMapper.increaseSubscribeCount(apiId);
        recordSubscribeBehavior(currentUserId, apiId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancel(SubscribeUserApiIdParam subscribeUserApiIdParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String apiId = subscribeUserApiIdParam.getApiId();
        SubscribeUser subscribeUser = getByUserAndApi(currentUserId, apiId);
        if (ObjectUtil.isEmpty(subscribeUser) || ObjectUtil.equal(subscribeUser.getStatus(), STATUS_EXPIRED)) {
            return;
        }
        subscribeUser.setStatus(STATUS_EXPIRED);
        this.updateById(subscribeUser);
        this.baseMapper.decreaseSubscribeCount(apiId);
    }

    @Override
    public SubscribeUserStatusResult status(String apiId) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        SubscribeUser subscribeUser = getByUserAndApi(currentUserId, apiId);
        SubscribeUserStatusResult result = new SubscribeUserStatusResult();
        result.setApiId(apiId);
        result.setStatus(ObjectUtil.isEmpty(subscribeUser) ? STATUS_EXPIRED : subscribeUser.getStatus());
        result.setSubscribed(ObjectUtil.isNotEmpty(subscribeUser) && ObjectUtil.equal(subscribeUser.getStatus(), STATUS_VALID));
        result.setCanCall(result.getSubscribed());
        result.setReason(result.getSubscribed() ? "subscribed" : "not subscribed");
        return result;
    }

    @Override
    public SubscribeUserStatusResult callPermission(String apiId) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        PublishMetadata metadata = publishMetadataMapper.selectById(apiId);

        SubscribeUserStatusResult result = status(apiId);
        if (ObjectUtil.isEmpty(metadata)) {
            result.setCanCall(false);
            result.setReason("API does not exist");
            return result;
        }
        if (!ObjectUtil.equal(metadata.getStatus(), API_STATUS_ONLINE)) {
            result.setCanCall(false);
            result.setReason("API is not online");
            return result;
        }
        if (ObjectUtil.equal(metadata.getFreeFlag(), FREE_FLAG_FREE)) {
            result.setCanCall(true);
            result.setReason("free API");
            return result;
        }

        SubscribeUser subscribeUser = getByUserAndApi(currentUserId, apiId);
        boolean validSubscribe = ObjectUtil.isNotEmpty(subscribeUser)
                && ObjectUtil.equal(subscribeUser.getStatus(), STATUS_VALID)
                && (subscribeUser.getExpireTime() == null || subscribeUser.getExpireTime().after(new Date()));
        result.setSubscribed(validSubscribe);
        result.setStatus(validSubscribe ? STATUS_VALID : STATUS_EXPIRED);
        result.setCanCall(validSubscribe);
        result.setReason(validSubscribe ? "subscribed" : "subscription required");
        return result;
    }

    @Override
    public List<SubscribeUserResult> myList(Integer status) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        LambdaQueryWrapper<SubscribeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SubscribeUser::getUserId, currentUserId)
                .orderByDesc(SubscribeUser::getSubscribeTime);
        if (ObjectUtil.isNotEmpty(status)) {
            queryWrapper.eq(SubscribeUser::getStatus, status);
        }
        List<SubscribeUser> subscribeUsers = this.list(queryWrapper);
        if (CollUtil.isEmpty(subscribeUsers)) {
            return new ArrayList<>();
        }

        Map<String, PublishMetadata> metadataMap = publishMetadataMapper.selectList(new LambdaQueryWrapper<PublishMetadata>()
                        .in(PublishMetadata::getApiId, subscribeUsers.stream().map(SubscribeUser::getApiId).collect(Collectors.toSet())))
                .stream().collect(Collectors.toMap(PublishMetadata::getApiId, Function.identity()));

        return subscribeUsers.stream().map(subscribeUser -> {
            PublishMetadata metadata = metadataMap.get(subscribeUser.getApiId());
            SubscribeUserResult result = new SubscribeUserResult();
            result.setSubscribeId(subscribeUser.getSubscribeId());
            result.setApiId(subscribeUser.getApiId());
            if (ObjectUtil.isNotEmpty(metadata)) {
                result.setApiName(metadata.getApiName());
                result.setImg(metadata.getImg());
                result.setShortDesc(metadata.getShortDesc());
            }
            result.setSubscribeTime(subscribeUser.getSubscribeTime());
            result.setExpireTime(subscribeUser.getExpireTime());
            result.setStatus(subscribeUser.getStatus());
            return result;
        }).collect(Collectors.toList());
    }

    private SubscribeUser getByUserAndApi(String userId, String apiId) {
        return this.getOne(new LambdaQueryWrapper<SubscribeUser>()
                .eq(SubscribeUser::getUserId, userId)
                .eq(SubscribeUser::getApiId, apiId));
    }

    private void checkApiExists(String apiId) {
        if (ObjectUtil.isEmpty(publishMetadataMapper.selectById(apiId))) {
            throw new CommonException("API does not exist");
        }
    }

    private void recordSubscribeBehavior(String userId, String apiId) {
        apiUserBehaviorService.recordBehavior(userId, BEHAVIOR_TYPE_SUBSCRIBE_API, BEHAVIOR_CONTENT_SUBSCRIBE_API, apiId);
    }
}
