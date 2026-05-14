package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UserCenterMyApiUpdateParam {

    @Schema(description = "API ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "apiId cannot be blank")
    private String apiId;

    @Schema(description = "API name")
    private String apiName;

    @Schema(description = "Category ID")
    private String categoryId;

    @Schema(description = "Image URL")
    private String img;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Short description")
    private String shortDesc;

    @Schema(description = "Scenarios")
    private String scenarios;

    @Schema(description = "Call URL")
    private String callUrl;

    @Schema(description = "Request method")
    private String requestMethod;

    @Schema(description = "Response type")
    private String responseType;

    @Schema(description = "Request headers JSON")
    private String requestHeaders;

    @Schema(description = "Request params JSON")
    private String requestParams;

    @Schema(description = "Tags JSON")
    private String tags;

    @Schema(description = "Params JSON")
    private String params;

    @Schema(description = "Free flag: 0-paid, 1-free")
    private Integer freeFlag;

    @Schema(description = "price")
    private BigDecimal price;

    @Schema(description = "Extra info")
    private String extInfo;
}
