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
package vip.xiaonuo.biz.modular.apicalllog.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * API调用记录表实体
 *
 * @author yy
 * @date  2025/12/02 10:08
 **/
@Getter
@Setter
@TableName("api_call_log")
public class ApiCallLog {

    /** 调用日志唯一标识 */
    @TableId
    @Schema(description = "调用日志唯一标识")
    private String logId;

    /** 关联用户ID */
    @Schema(description = "关联用户ID")
    private String userId;

    /** 关联API ID */
    @Schema(description = "关联API ID")
    private String apiId;

    /** 调用时间 */
    @Schema(description = "调用时间")
    private Date callTime;

    /** 调用参数 */
    @Schema(description = "调用参数")
    private String requestParams;

    /** 响应状态码 */
    @Schema(description = "响应状态码")
    private Integer responseCode;

    /** 响应信息 */
    @Schema(description = "响应信息")
    private String responseMsg;

    /** 调用IP地址 */
    @Schema(description = "调用IP地址")
    private String callIp;
}
