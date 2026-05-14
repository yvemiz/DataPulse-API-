package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterMyPostUpdateParam {

    @Schema(description = "Post ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "postId cannot be blank")
    private String postId;

    @Schema(description = "Category ID")
    private String categoryId;

    @Schema(description = "Title")
    private String title;

    @Schema(description = "Content")
    private String content;

    @Schema(description = "Post cover image")
    private String postImg;

    @Schema(description = "Post intro")
    private String postIntro;
}
