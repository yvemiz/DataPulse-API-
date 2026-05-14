package vip.xiaonuo.client.modular.usercenter.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@TableName("api_comment")
public class UserCenterApiComment {

    @TableId("comment_id")
    private String commentId;

    private String apiId;

    private String userId;

    private String parentId;

    private String content;

    private Date createTime;

    private Integer status;

    private Integer likeCount;
}
