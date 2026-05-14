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
package vip.xiaonuo.biz.modular.apipublishcontent.param;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 发布内容表编辑参数
 *
 * @author yy
 * @date  2025/12/02 10:22
 **/
@Getter
@Setter
public class ApiPublishContentEditParam {

    /** 发布记录唯一标识 */
    @ExcelProperty("发布记录唯一标识")
    @Schema(description = "发布记录唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "publishId不能为空")
    private String publishId;

    /** 审核状态：0-待审核，1-已通过，2-已驳回 */
    @ExcelProperty("审核状态：0-待审核，1-已通过，2-已驳回")
    @Schema(description = "审核状态：0-待审核，1-已通过，2-已驳回")
    private Integer auditStatus;

    /** 审核意见 */
    @ExcelProperty("审核意见")
    @Schema(description = "审核意见")
    private String auditOpinion;

}
