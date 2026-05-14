/*
 * Copyright [2022] [https://www.xiaonuo.vip]
 */
package vip.xiaonuo.client.modular.forumpostuser.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 论坛帖子实体
 */
@Getter
@Setter
@TableName("api_forum_post")
public class ForumPostUser {

    @TableId
    @Schema(description = "帖子唯一标识")
    private String postId;

    @Schema(description = "关联分类ID")
    private String categoryId;

    @Schema(description = "关联用户ID")
    private String userId;

    @Schema(description = "帖子标题")
    private String title;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "帖子封面图")
    private String postImg;

    @Schema(description = "帖子简介")
    private String postIntro;

    @Schema(description = "帖子内容")
    private String content;

    @Schema(description = "状态：0-待审核，1-已发布，2-已删除")
    private Integer status;

    @Schema(description = "关联发布内容ID")
    private String publishId;
}
