package vip.xiaonuo.client.modular.publishuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * Create-and-submit result.
 */
@Getter
@Setter
public class PublishUserCreateSubmitResult {

    @Schema(description = "API ID")
    private String apiId;

    @Schema(description = "发布记录ID")
    private String publishId;

    @Schema(description = "审核状态")
    private Integer auditStatus;
}
