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
package vip.xiaonuo.client.modular.behavior.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 用户行为记录实体
 *
 * @author TraeAI
 * @date 2026/04/14
 **/
@Getter
@Setter
@TableName("api_user_behavior")
public class ApiUserBehavior {

    /** 行为记录唯一标识 */
    @TableId
    @Schema(description = "行为记录唯一标识")
    private String behaviorId;

    /** 关联用户ID */
    @Schema(description = "关联用户ID")
    private String userId;

    /** 行为类型：1-搜索，2-点击API，3-订阅API */
    @Schema(description = "行为类型：1-搜索，2-点击API，3-订阅API")
    private Integer behaviorType;

    /** 行为内容（如搜索关键词） */
    @Schema(description = "行为内容（如搜索关键词）")
    private String content;

    /** 关联API ID */
    @Schema(description = "关联API ID")
    private String apiId;

    /** 行为时间 */
    @Schema(description = "行为时间")
    private Date behaviorTime;
}
