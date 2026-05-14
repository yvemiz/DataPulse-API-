package vip.xiaonuo.client.modular.forumcommentuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 论坛帖子评论结果
 */
@Getter
@Setter
public class ForumCommentUserResult {

    @Schema(description = "评论唯一标识")
    private String commentId;

    @Schema(description = "关联帖子ID")
    private String postId;

    @Schema(description = "关联用户ID")
    private String userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "父评论ID，空字符串表示根评论")
    private String parentId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "评论时间")
    private Date createTime;
}
