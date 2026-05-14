package vip.xiaonuo.client.modular.subscribeuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscribeUserApiIdParam {

    @Schema(description = "API ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "apiId不能为空")
    private String apiId;
}
