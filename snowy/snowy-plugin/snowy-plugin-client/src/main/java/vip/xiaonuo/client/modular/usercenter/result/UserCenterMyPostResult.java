package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserCenterMyPostResult {

    @Schema(description = "帖子ID")
    private String postId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "封面图")
    private String postImg;

    @Schema(description = "简介")
    private String postIntro;

    @Schema(description = "category ID")
    private String categoryId;

    @Schema(description = "content")
    private String content;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "发布记录ID")
    private String publishId;

    @Schema(description = "审核状态")
    private Integer auditStatus;

    @Schema(description = "审核意见")
    private String auditOpinion;

    @Schema(description = "浏览数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "update time")
    private Date updateTime;
}
