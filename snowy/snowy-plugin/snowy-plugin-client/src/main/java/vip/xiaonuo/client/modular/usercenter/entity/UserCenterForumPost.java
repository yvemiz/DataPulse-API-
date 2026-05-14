package vip.xiaonuo.client.modular.usercenter.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@TableName("api_forum_post")
public class UserCenterForumPost {

    @TableId("post_id")
    private String postId;

    private String categoryId;

    private String userId;

    private String title;

    private String content;

    private Date createTime;

    private Date updateTime;

    private Integer status;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private String publishId;

    private String postImg;

    private String postIntro;
}
