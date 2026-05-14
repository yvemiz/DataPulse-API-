package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterMyPostIdParam {

    @Schema(description = "Post ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "postId cannot be blank")
    private String postId;
}
