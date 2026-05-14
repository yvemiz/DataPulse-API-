package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterMyCommentQueryParam {

    @Schema(description = "评论类型：1-API评论，2-帖子评论")
    private Integer type;

    @Schema(description = "关键字")
    private String keyword;
}
