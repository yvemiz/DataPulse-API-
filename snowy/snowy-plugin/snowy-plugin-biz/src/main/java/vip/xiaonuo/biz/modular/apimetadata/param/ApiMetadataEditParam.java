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
package vip.xiaonuo.biz.modular.apimetadata.param;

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
 * API元数据表编辑参数
 *
 * @author yy
 * @date  2025/12/02 10:05
 **/
@Getter
@Setter
public class ApiMetadataEditParam {

    /** API唯一标识（UUID/自定义字符串） */
    @ExcelProperty("API唯一标识（UUID/自定义字符串）")
    @Schema(description = "API唯一标识（UUID/自定义字符串）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "apiId不能为空")
    private String apiId;

    /** API名称 */
    @ExcelProperty("API名称")
    @Schema(description = "API名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "apiName不能为空")
    private String apiName;

    /** 关联分类ID */
    @ExcelProperty("关联分类ID")
    @Schema(description = "关联分类ID")
    private String categoryId;

    /** API详细描述 */
    @ExcelProperty("API详细描述")
    @Schema(description = "API详细描述")
    private String description;

    @ExcelProperty("API图片")
    @Schema(description = "API图片")
    private String img;

    /** 标签数组（如["免费","实时"]） */
    @ExcelProperty("标签数组（如[免费,实时]）")
    @Schema(description = "标签数组（如[免费,实时]）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "tags不能为空")
    private String tags;

    /** 标签数组文本形式 */
    @ExcelProperty("标签数组文本形式")
    @Schema(description = "标签数组文本形式")
    private String tagsStr;

    /** API参数（输入/输出格式） */
    @ExcelProperty("API参数（输入/输出格式）")
    @Schema(description = "API参数（输入/输出格式）")
    private String params;

    /** API调用地址 */
    @ExcelProperty("API调用地址")
    @Schema(description = "API调用地址")
    private String callUrl;

    /** 请求方式（GET/POST） */
    @ExcelProperty("请求方式（GET/POST）")
    @Schema(description = "请求方式（GET/POST）")
    private String requestMethod;

    /** 状态：0-待审核，1-已上线，2-已下架 */
    @ExcelProperty("状态：0-待审核，1-已上线，2-已下架")
    @Schema(description = "状态：0-待审核，1-已上线，2-已下架")
    private Integer status;

    /** 是否免费：0-付费，1-免费 */
    @ExcelProperty("是否免费：0-付费，1-免费")
    @Schema(description = "是否免费：0-付费，1-免费")
    private Integer freeFlag;

    /** 价格 */
    @ExcelProperty("价格")
    @Schema(description = "价格")
    private BigDecimal price;

    /** 关联发布内容ID */
    @ExcelProperty("关联发布内容ID")
    @Schema(description = "关联发布内容ID")
    private String publishId;

    /** 扩展信息（如计费规则） */
    @ExcelProperty("扩展信息（如计费规则）")
    @Schema(description = "扩展信息（如计费规则）")
    private String extInfo;

}
