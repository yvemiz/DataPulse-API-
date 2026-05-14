package vip.xiaonuo.client.modular.usercenter.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@TableName("api_forum_comment")
public class UserCenterForumComment {

    @TableId("comment_id")
    private String commentId;

    private String postId;

    private String userId;

    private String parentId;

    private String content;

    private Integer likeCount;

    private Date createTime;

    private Integer status;
}
