package vip.xiaonuo.client.modular.publishuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Create metadata and submit publish param.
 */
@Getter
@Setter
public class PublishUserCreateSubmitParam {

    @Schema(description = "API名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "apiName不能为空")
    private String apiName;

    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "categoryId不能为空")
    private String categoryId;

    @Schema(description = "API详细描述", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "description不能为空")
    private String description;

    @Schema(description = "API简述")
    private String shortDesc;

    @Schema(description = "API图片")
    private String img;

    @Schema(description = "应用场景")
    private String scenarios;

    @Schema(description = "调用地址")
    private String callUrl;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "返回类型")
    private String responseType;

    @Schema(description = "请求头，JSON字符串")
    private String requestHeaders;

    @Schema(description = "请求参数，JSON字符串")
    private String requestParams;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "API参数说明，建议传JSON字符串；若不传则默认取requestParams")
    private String params;

    @Schema(description = "是否免费：0-付费，1-免费", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "freeFlag不能为空")
    private Integer freeFlag;

    @Schema(description = "price", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "price cannot be null")
    private BigDecimal price;

    @Schema(description = "扩展信息")
    private String extInfo;

    @Schema(description = "协议类型：0-REST API，1-MCP Server，默认为0")
    private Integer protocolType;
}
