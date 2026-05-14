package vip.xiaonuo.client.modular.forumpostuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForumPostUserIdParam {

    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "postId不能为空")
    private String postId;
}
