package vip.xiaonuo.client.modular.forumcommentuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 论坛评论ID参数
 */
@Getter
@Setter
public class ForumCommentUserIdParam {

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "commentId cannot be blank")
    private String commentId;
}
