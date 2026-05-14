package vip.xiaonuo.client.modular.forumcommentuser.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 论坛帖子评论实体
 */
@Getter
@Setter
@TableName("api_forum_comment")
public class ForumCommentUser {

    @TableId
    @Schema(description = "评论唯一标识")
    private String commentId;

    @Schema(description = "关联帖子ID")
    private String postId;

    @Schema(description = "关联用户ID")
    private String userId;

    @Schema(description = "父评论ID，空字符串表示根评论")
    private String parentId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论时间")
    private Date createTime;

    @Schema(description = "status: 0-hidden, 1-normal")
    private Integer status;
}
