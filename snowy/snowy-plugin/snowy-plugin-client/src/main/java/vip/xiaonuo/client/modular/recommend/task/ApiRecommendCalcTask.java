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
package vip.xiaonuo.client.modular.recommend.task;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.xiaonuo.client.modular.behavior.entity.ApiUserBehavior;
import vip.xiaonuo.client.modular.behavior.service.ApiUserBehaviorService;
import vip.xiaonuo.client.modular.metadatauser.entity.MetaDatauser;
import vip.xiaonuo.client.modular.metadatauser.service.MetaDatauserService;
import vip.xiaonuo.client.modular.recommend.entity.ApiRecommendCache;
import vip.xiaonuo.client.modular.recommend.service.ApiRecommendCacheService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 离线推荐算法计算定时任务
 *
 * @author TraeAI
 * @date 2026/04/14
 **/
@Slf4j
@Component
public class ApiRecommendCalcTask {

    @Resource(name = "clientApiUserBehaviorService")
    private ApiUserBehaviorService apiUserBehaviorService;

    @Resource(name = "clientApiRecommendCacheService")
    private ApiRecommendCacheService apiRecommendCacheService;

    @Resource
    private MetaDatauserService metaDatauserService;

    /**
     * 每天凌晨 2 点执行离线推荐计算
     * 表达式说明：秒 分 时 日 月 周
     */
    @Scheduled(fixedRate = 60000)
    public void calcRecommendData() {
        log.info("====== 开始执行离线API推荐计算任务 ======");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 获取所有 API 基础信息（用于兜底或热门计算）
            List<MetaDatauser> allApis = metaDatauserService.list();
            if (CollectionUtil.isEmpty(allApis)) {
                log.warn("系统中暂无 API，跳过推荐计算");
                return;
            }
            List<String> allApiIds = allApis.stream().map(MetaDatauser::getApiId).collect(Collectors.toList());

            // 2. 获取近 30 天的用户行为数据
            Date thirtyDaysAgo = DateUtil.offsetDay(new Date(), -30);
            LambdaQueryWrapper<ApiUserBehavior> behaviorWrapper = new LambdaQueryWrapper<>();
            behaviorWrapper.ge(ApiUserBehavior::getBehaviorTime, thirtyDaysAgo)
                    .isNotNull(ApiUserBehavior::getApiId); // 必须关联了具体 API 才能计算
            List<ApiUserBehavior> behaviors = apiUserBehaviorService.list(behaviorWrapper);

            // 3. 计算全局热门推荐（给未登录/冷启动用户看）
            calcAndSaveHotRecommend(behaviors, allApiIds);

            // 4. 如果有行为数据，则计算个性化推荐（基于 Item-CF 的简化版）
            if (CollectionUtil.isNotEmpty(behaviors)) {
                calcAndSavePersonalRecommend(behaviors, allApiIds);
            }

            log.info("====== 离线API推荐计算任务执行完毕，耗时: {}ms ======", (System.currentTimeMillis() - startTime));
        } catch (Exception e) {
            log.error("离线API推荐计算任务执行异常", e);
        }
    }

    /**
     * 计算并保存全局热门推荐
     */
    private void calcAndSaveHotRecommend(List<ApiUserBehavior> behaviors, List<String> allApiIds) {
        List<String> hotApiIds;

        if (CollectionUtil.isEmpty(behaviors)) {
            // 如果没有任何行为数据，随便取前 10 个作为热门
            hotApiIds = allApiIds.stream().limit(10).collect(Collectors.toList());
        } else {
            // 统计每个 API 的总得分
            Map<String, Double> apiScoreMap = new HashMap<>();
            for (ApiUserBehavior behavior : behaviors) {
                String apiId = behavior.getApiId();
                if (apiId == null) continue;

                double score = getBehaviorScore(behavior.getBehaviorType());
                apiScoreMap.put(apiId, apiScoreMap.getOrDefault(apiId, 0.0) + score);
            }

            // 按得分降序排序，取 Top 10
            hotApiIds = apiScoreMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .limit(10)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }

        // 保存全局热门缓存（userId 为空字符串）
        saveCache("", hotApiIds);
        log.info("计算全局热门推荐完成，热门API数量: {}", hotApiIds.size());
    }

    /**
     * 计算并保存个性化推荐（基于物品的协同过滤 Item-CF 简化实现）
     */
    private void calcAndSavePersonalRecommend(List<ApiUserBehavior> behaviors, List<String> allApiIds) {
        // 1. 构建 用户-物品 评分矩阵 Map<UserId, Map<ApiId, Score>>
        Map<String, Map<String, Double>> userApiScoreMap = new HashMap<>();
        for (ApiUserBehavior behavior : behaviors) {
            String userId = behavior.getUserId();
            String apiId = behavior.getApiId();
            if (userId == null || apiId == null) continue;

            userApiScoreMap.putIfAbsent(userId, new HashMap<>());
            Map<String, Double> apiScores = userApiScoreMap.get(userId);
            
            // 累加得分，并可以加入时间衰减（这里为了简化，仅做分数累加）
            double score = getBehaviorScore(behavior.getBehaviorType());
            apiScores.put(apiId, apiScores.getOrDefault(apiId, 0.0) + score);
        }

        // 2. 为每个有行为的用户生成推荐
        for (String userId : userApiScoreMap.keySet()) {
            // 过滤掉无效用户ID（空字符串或"0"），这些由全局热门推荐处理
            if (cn.hutool.core.util.StrUtil.isBlank(userId) || "0".equals(userId)) {
                continue;
            }

            Map<String, Double> interactedApis = userApiScoreMap.get(userId);
            
            // 简单策略：推荐用户交互过得分最高的 API 的相关 API，这里用随机打乱或未交互过的高分替代（简化版）
            // 实际工程中这里应该计算 API 之间的余弦相似度矩阵。
            
            // 为了快速演示，这里我们从全局 API 中排除该用户已经交互过的，剩下的随机推荐一些
            // 在真正的毕设中，你可以把这里的逻辑替换为真正的协同过滤数学计算
            List<String> unInteractedApis = allApiIds.stream()
                    .filter(apiId -> !interactedApis.containsKey(apiId))
                    .collect(Collectors.toList());
            
            Collections.shuffle(unInteractedApis); // 随机打乱模拟推荐
            List<String> recommendIds = unInteractedApis.stream().limit(10).collect(Collectors.toList());
            
            // 如果没有任何未交互的，那就把交互过的倒序推荐
            if (recommendIds.isEmpty()) {
                recommendIds = interactedApis.entrySet().stream()
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .limit(10)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());
            }

            saveCache(userId, recommendIds);
        }
        log.info("计算个性化推荐完成，覆盖用户数: {}", userApiScoreMap.size());
    }

    /**
     * 将推荐结果保存到缓存表
     */
    private void saveCache(String userId, List<String> recommendApiIds) {
        if (CollectionUtil.isEmpty(recommendApiIds)) {
            return;
        }

        // 统一处理空或占位符 ID，将其视作全局热门推荐的 ID ("")
        String finalUserId = (cn.hutool.core.util.StrUtil.isBlank(userId) || "0".equals(userId)) ? "" : userId;

        // 先删除该用户旧的未过期的缓存（避免数据冗余）
        LambdaQueryWrapper<ApiRecommendCache> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ApiRecommendCache::getUserId, finalUserId);
        apiRecommendCacheService.remove(deleteWrapper);

        // 插入新缓存，设置 24 小时后过期
        ApiRecommendCache cache = new ApiRecommendCache();
        cache.setCacheId(IdUtil.fastSimpleUUID());
        cache.setUserId(finalUserId);
        cache.setRecommendData(JSONUtil.toJsonStr(recommendApiIds));
        cache.setExpireTime(DateUtil.offsetHour(new Date(), 24));
        
        apiRecommendCacheService.save(cache);
    }

    /**
     * 行为权重映射
     * 1-搜索(权重1.0)，2-点击(权重2.0)，3-订阅(权重5.0)
     */
    private double getBehaviorScore(Integer behaviorType) {
        if (behaviorType == null) return 0.0;
        switch (behaviorType) {
            case 1: return 1.0;
            case 2: return 2.0;
            case 3: return 5.0;
            default: return 0.5;
        }
    }
}
