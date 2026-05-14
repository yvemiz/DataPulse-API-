package vip.xiaonuo.client.modular.publishuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Publish add param.
 */
@Getter
@Setter
public class PublishUserAddParam {

    @Schema(description = "关联的API ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "relatedId不能为空")
    private String relatedId;
}
