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
package vip.xiaonuo.client.modular.metadatauser.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.auth.core.util.StpClientLoginUserUtil;
import vip.xiaonuo.auth.core.pojo.SaBaseClientLoginUser;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.client.modular.metadatauser.result.MetaDatauserResult;
import vip.xiaonuo.client.modular.metadatauser.service.MetaDatauserService;
import vip.xiaonuo.client.modular.behavior.service.ApiUserBehaviorService;
import vip.xiaonuo.client.modular.recommend.task.ApiRecommendCalcTask;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * API元数据控制器
 *
 * @author TraeAI
 * @date 2026/02/01
 */
@Tag(name = "API元数据控制器")
@RestController
@Validated
@Slf4j
public class MetaDatauserController {

    @Resource
    private MetaDatauserService metaDatauserService;

    @Resource(name = "clientApiUserBehaviorService")
    private ApiUserBehaviorService apiUserBehaviorService;

    @Resource
    private ApiRecommendCalcTask apiRecommendCalcTask;

    /**
     * 获取API元数据列表（查询所有）
     *
     * @author TraeAI
     * @date 2026/02/01
     */
    @Operation(summary = "获取API元数据列表（查询所有）")
    @GetMapping("/client/metadatauser/list")
    public CommonResult<List<MetaDatauserResult>> list(@RequestParam(value = "categoryId", required = false) String categoryId) {
        return CommonResult.data(metaDatauserService.getMetaDataList(categoryId));
    }

    /**
     * 获取API元数据详情
     *
     * @author TraeAI
     * @date 2026/02/01
     */
    @Operation(summary = "获取API元数据详情")
    
    @GetMapping("/client/metadatauser/detail")
    public CommonResult<MetaDatauserResult> detail(@RequestParam("apiId") String apiId) {
        // 记录点击行为
        String userId = "";
        try {
            SaBaseClientLoginUser clientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
            if (clientLoginUser != null) {
                userId = clientLoginUser.getId();
            } else {
                log.info("API详情访问记录：用户未登录，将记录为匿名行为");
            }
        } catch (Exception e) {
            log.error("获取登录用户ID异常：", e);
        }
        apiUserBehaviorService.recordBehavior(userId, 2, "点击API详情", apiId);
        
        return CommonResult.data(metaDatauserService.detail(apiId));
    }

    /**
     * 搜索API元数据
     *
     * @author TraeAI
     * @date 2026/02/01
     */
    @Operation(summary = "搜索API元数据")
    @GetMapping("/client/metadatauser/search")
    public CommonResult<List<MetaDatauserResult>> search(@RequestParam(value = "keyword", required = false) String keyword) {
        // 记录搜索行为
        String userId = "";
        try {
            SaBaseClientLoginUser clientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
            if (clientLoginUser != null) {
                userId = clientLoginUser.getId();
            } else {
                log.info("API搜索记录：用户未登录，将记录为匿名行为");
            }
        } catch (Exception e) {
            log.error("获取登录用户ID异常：", e);
        }
        apiUserBehaviorService.recordBehavior(userId, 1, keyword, null);

        return CommonResult.data(metaDatauserService.search(keyword));
    }

    /**
     * 获取推荐API列表（基于用户行为）
     *
     * @author TraeAI
     * @date 2026/04/14
     */
    @Operation(summary = "获取推荐API列表（基于用户行为）")
    @GetMapping("/client/metadatauser/recommend")
    public CommonResult<List<MetaDatauserResult>> recommend() {
        // 获取当前登录用户ID，如果是未登录或无法获取，则传空字符串（表示获取热门推荐）
        String userId = "";
        try {
            SaBaseClientLoginUser clientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
            if (clientLoginUser != null) {
                userId = clientLoginUser.getId();
            }
        } catch (Exception e) {
            // 未登录情况
        }
        return CommonResult.data(metaDatauserService.recommend(userId));
    }

    @Operation(summary = "Refresh API recommend cache")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/metadatauser/recommend/refresh")
    public CommonResult<String> refreshRecommend() {
        apiRecommendCalcTask.calcRecommendData();
        return CommonResult.ok();
    }
}
