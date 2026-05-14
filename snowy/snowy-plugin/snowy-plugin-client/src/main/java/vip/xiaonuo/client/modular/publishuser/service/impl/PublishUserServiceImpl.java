package vip.xiaonuo.client.modular.publishuser.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.metadatauser.entity.MetaDatauser;
import vip.xiaonuo.client.modular.metadatauser.mapper.MetaDatauserMapper;
import vip.xiaonuo.client.modular.publishuser.entity.PublishMetadata;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishMetadataMapper;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishUserMapper;
import vip.xiaonuo.client.modular.publishuser.param.PublishUserAddParam;
import vip.xiaonuo.client.modular.publishuser.param.PublishUserCreateSubmitParam;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserCreateSubmitResult;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserResult;
import vip.xiaonuo.client.modular.publishuser.service.PublishUserService;
import vip.xiaonuo.common.exception.CommonException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Publish service impl.
 */
@Service
public class PublishUserServiceImpl extends ServiceImpl<PublishUserMapper, PublishUser> implements PublishUserService {

    private static final int PUBLISH_TYPE_API = 1;
    private static final int AUDIT_STATUS_PENDING = 0;
    private static final int AUDIT_STATUS_APPROVED = 1;
    private static final int FREE_FLAG_PAID = 0;
    private static final int FREE_FLAG_FREE = 1;

    @Resource
    private MetaDatauserMapper metaDatauserMapper;

    @Resource
    private PublishMetadataMapper publishMetadataMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PublishUserCreateSubmitResult createAndSubmit(PublishUserCreateSubmitParam publishUserCreateSubmitParam) {
        validatePrice(publishUserCreateSubmitParam.getFreeFlag(), publishUserCreateSubmitParam.getPrice());

        String currentUserId = StpClientUtil.getLoginIdAsString();
        String apiId = IdUtil.getSnowflakeNextIdStr();
        String publishId = IdUtil.getSnowflakeNextIdStr();
        Date now = new Date();

        PublishUser publishUser = new PublishUser();
        publishUser.setPublishId(publishId);
        publishUser.setUserId(currentUserId);
        publishUser.setPublishType(PUBLISH_TYPE_API);
        publishUser.setRelatedId(apiId);
        publishUser.setAuditStatus(AUDIT_STATUS_PENDING);
        publishUser.setCreateTime(now);
        this.save(publishUser);

        PublishMetadata publishMetadata = new PublishMetadata();
        publishMetadata.setApiId(apiId);
        publishMetadata.setApiName(publishUserCreateSubmitParam.getApiName());
        publishMetadata.setCategoryId(publishUserCreateSubmitParam.getCategoryId());
        publishMetadata.setImg(publishUserCreateSubmitParam.getImg());
        publishMetadata.setDescription(publishUserCreateSubmitParam.getDescription());
        publishMetadata.setShortDesc(publishUserCreateSubmitParam.getShortDesc());
        publishMetadata.setScenarios(publishUserCreateSubmitParam.getScenarios());
        publishMetadata.setCallUrl(publishUserCreateSubmitParam.getCallUrl());
        publishMetadata.setRequestMethod(publishUserCreateSubmitParam.getRequestMethod());
        publishMetadata.setResponseType(publishUserCreateSubmitParam.getResponseType());
        publishMetadata.setRequestHeaders(publishUserCreateSubmitParam.getRequestHeaders());
        publishMetadata.setRequestParams(publishUserCreateSubmitParam.getRequestParams());
        publishMetadata.setTags(publishUserCreateSubmitParam.getTags());
        publishMetadata.setParams(StrUtil.blankToDefault(publishUserCreateSubmitParam.getParams(),
                StrUtil.blankToDefault(publishUserCreateSubmitParam.getRequestParams(), "")));
        publishMetadata.setStatus(AUDIT_STATUS_PENDING);
        publishMetadata.setProtocolType(
                ObjectUtil.isNotEmpty(publishUserCreateSubmitParam.getProtocolType())
                        ? publishUserCreateSubmitParam.getProtocolType() : 0
        );
        publishMetadata.setSubscribeCount(0);
        publishMetadata.setCallCount(0);
        publishMetadata.setCommentCount(0);
        publishMetadata.setFreeFlag(publishUserCreateSubmitParam.getFreeFlag());
        publishMetadata.setPrice(normalizePrice(publishUserCreateSubmitParam.getPrice()));
        publishMetadata.setPublishId(publishId);
        publishMetadata.setExtInfo(publishUserCreateSubmitParam.getExtInfo());
        publishMetadata.setCreateTime(now);
        publishMetadata.setUpdateTime(now);
        publishMetadataMapper.insert(publishMetadata);

        PublishUserCreateSubmitResult result = new PublishUserCreateSubmitResult();
        result.setApiId(apiId);
        result.setPublishId(publishId);
        result.setAuditStatus(AUDIT_STATUS_PENDING);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String add(PublishUserAddParam publishUserAddParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String apiId = publishUserAddParam.getRelatedId();

        MetaDatauser metaDatauser = metaDatauserMapper.selectById(apiId);
        if (ObjectUtil.isEmpty(metaDatauser)) {
            throw new CommonException("关联的API元数据不存在");
        }

        LambdaQueryWrapper<PublishUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getRelatedId, apiId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API)
                .in(PublishUser::getAuditStatus, AUDIT_STATUS_PENDING, AUDIT_STATUS_APPROVED);
        if (this.count(queryWrapper) > 0) {
            throw new CommonException("该API已提交发布申请，请勿重复提交");
        }

        PublishUser publishUser = new PublishUser();
        publishUser.setPublishId(IdUtil.getSnowflakeNextIdStr());
        publishUser.setUserId(currentUserId);
        publishUser.setPublishType(PUBLISH_TYPE_API);
        publishUser.setRelatedId(apiId);
        publishUser.setAuditStatus(AUDIT_STATUS_PENDING);
        publishUser.setCreateTime(new Date());
        this.save(publishUser);

        this.baseMapper.updateMetadataPublishId(apiId, publishUser.getPublishId());
        return publishUser.getPublishId();
    }

    @Override
    public List<PublishUserResult> myList(Integer auditStatus) {
        String currentUserId = StpClientUtil.getLoginIdAsString();

        LambdaQueryWrapper<PublishUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API)
                .orderByDesc(PublishUser::getCreateTime);
        if (ObjectUtil.isNotEmpty(auditStatus)) {
            queryWrapper.eq(PublishUser::getAuditStatus, auditStatus);
        }

        List<PublishUser> publishUsers = this.list(queryWrapper);
        if (CollUtil.isEmpty(publishUsers)) {
            return new ArrayList<>();
        }

        return publishUsers.stream().map(this::buildResult).collect(Collectors.toList());
    }

    @Override
    public PublishUserResult detail(String publishId) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        PublishUser publishUser = this.getOne(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getPublishId, publishId)
                .eq(PublishUser::getUserId, currentUserId)
                .eq(PublishUser::getPublishType, PUBLISH_TYPE_API));
        if (ObjectUtil.isEmpty(publishUser)) {
            throw new CommonException("发布记录不存在");
        }
        return buildResult(publishUser);
    }

    private PublishUserResult buildResult(PublishUser publishUser) {
        PublishUserResult result = BeanUtil.copyProperties(publishUser, PublishUserResult.class);
        MetaDatauser metaDatauser = metaDatauserMapper.selectById(publishUser.getRelatedId());
        if (ObjectUtil.isNotEmpty(metaDatauser)) {
            result.setApiName(metaDatauser.getApiName());
            result.setImg(metaDatauser.getImg());
            result.setShortDesc(metaDatauser.getShortDesc());
            result.setDescription(metaDatauser.getDescription());
            result.setPrice(metaDatauser.getPrice());
        }
        return result;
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
}
