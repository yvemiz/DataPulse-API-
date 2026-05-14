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
package vip.xiaonuo.client.modular.metadatauser.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.categoryclient.entity.CategoryClient;
import vip.xiaonuo.client.modular.categoryclient.mapper.CategoryClientMapper;
import vip.xiaonuo.client.modular.metadatauser.entity.MetaDatauser;
import vip.xiaonuo.client.modular.metadatauser.mapper.MetaDatauserMapper;
import vip.xiaonuo.client.modular.metadatauser.result.MetaDatauserResult;
import vip.xiaonuo.client.modular.metadatauser.service.MetaDatauserService;
import vip.xiaonuo.client.modular.recommend.service.ApiRecommendCacheService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * API元数据Service接口实现类
 *
 * @author TraeAI
 * @date 2026/02/01
 **/
@Service
public class MetaDatauserServiceImpl extends ServiceImpl<MetaDatauserMapper, MetaDatauser> implements MetaDatauserService {

    private static final int API_STATUS_ONLINE = 1;

    @Resource
    private CategoryClientMapper categoryClientMapper;

    @Resource(name = "clientApiRecommendCacheService")
    private ApiRecommendCacheService apiRecommendCacheService;

    @Override
    public List<MetaDatauserResult> getMetaDataList(String categoryId) {
        // 查询所有
        LambdaQueryWrapper<MetaDatauser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MetaDatauser::getStatus, API_STATUS_ONLINE);

        // 如果传了分类ID，直接作为查询条件
        if (ObjectUtil.isNotEmpty(categoryId)) {
            queryWrapper.eq(MetaDatauser::getCategoryId, categoryId);
        }

        // 如果需要排序，可以在这里添加，例如：
        // queryWrapper.orderByAsc(MetaDatauser::getApiId);

        List<MetaDatauser> metaDataList = super.list(queryWrapper);

        // 转换为返回格式
        if (CollectionUtil.isEmpty(metaDataList)) {
            return CollectionUtil.newArrayList();
        }

        return convertToResultList(metaDataList);
    }

    @Override
    public MetaDatauserResult detail(String apiId) {
        MetaDatauser metaData = this.getById(apiId);
        if (metaData == null || !ObjectUtil.equal(metaData.getStatus(), API_STATUS_ONLINE)) {
            return null;
        }
        return convertToResult(metaData);
    }

    @Override
    public List<MetaDatauserResult> search(String keyword) {
        LambdaQueryWrapper<MetaDatauser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MetaDatauser::getStatus, API_STATUS_ONLINE);
        if (ObjectUtil.isNotEmpty(keyword)) {
            queryWrapper.like(MetaDatauser::getApiName, keyword);
        }
        
        List<MetaDatauser> metaDataList = super.list(queryWrapper);
        
        if (CollectionUtil.isEmpty(metaDataList)) {
            return CollectionUtil.newArrayList();
        }

        return convertToResultList(metaDataList);
    }

    @Override
    public List<MetaDatauserResult> recommend(String userId) {
        // 1. 获取推荐缓存中的 API ID 列表
        List<String> recommendApiIds = apiRecommendCacheService.getRecommendApiIds(userId);
        
        // 2. 如果缓存不存在或已过期，则执行兜底策略
        if (CollectionUtil.isEmpty(recommendApiIds)) {
            // 如果用户有 ID，但是没有个人推荐缓存，尝试去获取全局热门推荐（userId 为空）
            if (cn.hutool.core.util.StrUtil.isNotBlank(userId)) {
                recommendApiIds = apiRecommendCacheService.getRecommendApiIds("");
            }
            
            // 3. 如果还是没有推荐结果（或者热榜缓存也没有），走最后的兜底：返回最新的 10 个 API
            if (CollectionUtil.isEmpty(recommendApiIds)) {
                LambdaQueryWrapper<MetaDatauser> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(MetaDatauser::getStatus, API_STATUS_ONLINE);
                queryWrapper.last("LIMIT 10");
                List<MetaDatauser> metaDataList = super.list(queryWrapper);
                return convertToResultList(metaDataList);
            }
        }
        
        // 4. 根据缓存的 API IDs 查询具体的 API 数据
        LambdaQueryWrapper<MetaDatauser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(MetaDatauser::getApiId, recommendApiIds);
        queryWrapper.eq(MetaDatauser::getStatus, API_STATUS_ONLINE);
        List<MetaDatauser> metaDataList = super.list(queryWrapper);
        
        // 5. 由于 in 查询可能会打乱原始的推荐排序，我们在内存中根据 recommendApiIds 重新排序
        List<MetaDatauser> sortedList = CollectionUtil.newArrayList();
        for (String apiId : recommendApiIds) {
            metaDataList.stream()
                .filter(item -> item.getApiId().equals(apiId))
                .findFirst()
                .ifPresent(sortedList::add);
        }
        
        return convertToResultList(sortedList);
    }

    /**
     * 将实体列表转换为返回结果列表
     */
    private List<MetaDatauserResult> convertToResultList(List<MetaDatauser> metaDataList) {
        if (CollectionUtil.isEmpty(metaDataList)) {
            return CollectionUtil.newArrayList();
        }

        return metaDataList.stream().map(this::convertToResult).collect(java.util.stream.Collectors.toList());
    }

    private MetaDatauserResult convertToResult(MetaDatauser metaData) {
        MetaDatauserResult result = new MetaDatauserResult();
        result.setApiId(metaData.getApiId());
        result.setApiName(metaData.getApiName());
        result.setImg(metaData.getImg());
        result.setDescription(metaData.getDescription());
        result.setShortDesc(metaData.getShortDesc());
        result.setScenarios(metaData.getScenarios());
        result.setCallUrl(metaData.getCallUrl());
        result.setRequestMethod(metaData.getRequestMethod());
        result.setResponseType(metaData.getResponseType());
        result.setRequestHeaders(metaData.getRequestHeaders());
        result.setRequestParams(metaData.getRequestParams());
        result.setTags(metaData.getTags());
        result.setStatus(metaData.getStatus());
        result.setSubscribeCount(metaData.getSubscribeCount());
        result.setCallCount(metaData.getCallCount());
        result.setCommentCount(metaData.getCommentCount());
        result.setFreeFlag(metaData.getFreeFlag());
        result.setPrice(metaData.getPrice());
        result.setProtocolType(metaData.getProtocolType());
        result.setExtInfo(metaData.getExtInfo());
        return result;
    }
}
