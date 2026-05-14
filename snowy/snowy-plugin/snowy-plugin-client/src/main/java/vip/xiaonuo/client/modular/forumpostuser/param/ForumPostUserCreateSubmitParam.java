package vip.xiaonuo.client.modular.forumpostuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForumPostUserCreateSubmitParam {

    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "categoryId不能为空")
    private String categoryId;

    @Schema(description = "帖子标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "title不能为空")
    private String title;

    @Schema(description = "帖子封面图")
    private String postImg;

    @Schema(description = "帖子简介")
    private String postIntro;

    @Schema(description = "帖子内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "content不能为空")
    private String content;
}
