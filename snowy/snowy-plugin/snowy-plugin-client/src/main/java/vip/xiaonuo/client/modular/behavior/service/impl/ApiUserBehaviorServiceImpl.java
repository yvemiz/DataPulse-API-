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
package vip.xiaonuo.client.modular.behavior.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.behavior.entity.ApiUserBehavior;
import vip.xiaonuo.client.modular.behavior.mapper.ApiUserBehaviorMapper;
import vip.xiaonuo.client.modular.behavior.service.ApiUserBehaviorService;

import java.util.Date;

/**
 * 用户行为记录Service接口实现类
 *
 * @author TraeAI
 * @date 2026/04/14
 **/
@Service("clientApiUserBehaviorService")
public class ApiUserBehaviorServiceImpl extends ServiceImpl<ApiUserBehaviorMapper, ApiUserBehavior> implements ApiUserBehaviorService {

    @Async
    @Override
    public void recordBehavior(String userId, Integer type, String content, String apiId) {
        // 即使没有用户ID（游客），也允许记录行为，用于计算全局热门推荐
        // 统一将游客 ID 记录为空字符串 ""
        String finalUserId = StrUtil.isBlank(userId) ? "" : userId;
        
        ApiUserBehavior behavior = new ApiUserBehavior();
        behavior.setBehaviorId(IdUtil.fastSimpleUUID());
        behavior.setUserId(finalUserId);
        behavior.setBehaviorType(type);
        behavior.setContent(content == null ? "" : content);
        behavior.setApiId(apiId);
        behavior.setBehaviorTime(new Date());
        this.save(behavior);
    }
}
