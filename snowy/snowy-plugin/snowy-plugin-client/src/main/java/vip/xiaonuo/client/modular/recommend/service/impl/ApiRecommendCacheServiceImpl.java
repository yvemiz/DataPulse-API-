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
package vip.xiaonuo.client.modular.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.recommend.entity.ApiRecommendCache;
import vip.xiaonuo.client.modular.recommend.mapper.ApiRecommendCacheMapper;
import vip.xiaonuo.client.modular.recommend.service.ApiRecommendCacheService;

import java.util.Date;
import java.util.List;

/**
 * 推荐结果缓存表Service接口实现类
 *
 * @author TraeAI
 * @date 2026/04/14
 **/
@Service("clientApiRecommendCacheService")
public class ApiRecommendCacheServiceImpl extends ServiceImpl<ApiRecommendCacheMapper, ApiRecommendCache> implements ApiRecommendCacheService {

    @Override
    public List<String> getRecommendApiIds(String userId) {
        String queryUserId = StrUtil.isBlank(userId) ? "" : userId;

        LambdaQueryWrapper<ApiRecommendCache> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApiRecommendCache::getUserId, queryUserId)
                    .gt(ApiRecommendCache::getExpireTime, new Date()) // 只查未过期的
                    .orderByDesc(ApiRecommendCache::getExpireTime) // 如果有多条，取最新的
                    .last("LIMIT 1");

        ApiRecommendCache cache = this.getOne(queryWrapper);

        if (cache != null && StrUtil.isNotBlank(cache.getRecommendData())) {
            try {
                // 假设 recommend_data 存的是 JSON 数组：["id1", "id2", ...]
                return JSONUtil.toList(cache.getRecommendData(), String.class);
            } catch (Exception e) {
                // 解析失败
                return CollectionUtil.newArrayList();
            }
        }
        
        return CollectionUtil.newArrayList();
    }
}
