package vip.xiaonuo.client.modular.forumpostuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForumPostUserCreateSubmitResult {

    @Schema(description = "帖子ID")
    private String postId;

    @Schema(description = "发布记录ID")
    private String publishId;

    @Schema(description = "审核状态")
    private Integer auditStatus;
}
