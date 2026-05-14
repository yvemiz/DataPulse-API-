package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserCenterMyCommentResult {

    @Schema(description = "评论ID")
    private String commentId;

    @Schema(description = "评论类型：1-API评论，2-帖子评论")
    private Integer type;

    @Schema(description = "目标ID")
    private String targetId;

    @Schema(description = "目标标题")
    private String targetTitle;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "创建时间")
    private Date createTime;
}
