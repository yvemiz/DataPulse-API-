package vip.xiaonuo.client.modular.forumpostuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForumPostUserResult {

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

    @Schema(description = "帖子详情图URL")
    private String postImg;

    @Schema(description = "帖子介绍/简介")
    private String postIntro;

    @Schema(description = "帖子内容")
    private String content;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;
}
