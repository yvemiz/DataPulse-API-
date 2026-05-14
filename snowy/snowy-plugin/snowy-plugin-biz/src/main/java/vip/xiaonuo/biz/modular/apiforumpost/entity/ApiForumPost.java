/*
 * Copyright [2022] [https://www.xiaonuo.vip]
 *
 * Snowy采用APACHE LICENSE 2.0开源协议，您在使用过程中，需要注意以下几点：
 *
 * 1.请不要删除和修改根目录下的LICENSE文件。
 * 2.请不要删除和修改Snowy源码头部的版权声明。
 * 3.本项目代码可免费商业使用，商业使用请保留源码和相关描述文件的项目出处，作者声明等。
 * 4.分发源码时候，请注明软件出处 https://www.xiaonuo.vip
 * 5.不可二次分发开源参与同类竞品，如有想法可联系团队xiaonuobase@qq.com商议合作。
 * 6.若您的项目无法满足以上几点，需要更多功能代码，获取Snowy商业授权许可，请在官网购买授权，地址为 https://www.xiaonuo.vip
 */
package vip.xiaonuo.biz.modular.apiforumpost.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 论坛帖子表实体
 *
 * @author yy
 * @date  2025/12/02 10:17
 **/
@Getter
@Setter
@TableName("api_forum_post")
public class ApiForumPost {

    /** 帖子唯一标识 */
    @TableId
    @Schema(description = "帖子唯一标识")
    private String postId;

    /** 关联分类ID */
    @Schema(description = "关联分类ID")
    private String categoryId;

    /** 关联用户ID */
    @Schema(description = "关联用户ID")
    private String userId;

    /** 帖子标题 */
    @Schema(description = "帖子标题")
    private String title;

    /** 帖子内容 */
    @Schema(description = "帖子内容")
    private String content;

    /** 发布时间 */
    @Schema(description = "发布时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.UPDATE)
    private Date updateTime;

    /** 状态：0-待审核，1-已发布，2-已删除 */
    @Schema(description = "状态：0-待审核，1-已发布，2-已删除")
    private Integer status;

    /** 浏览量 */
    @Schema(description = "浏览量")
    private Integer viewCount;

    /** 点赞数 */
    @Schema(description = "点赞数")
    private Integer likeCount;

    /** 评论数 */
    @Schema(description = "评论数")
    private Integer commentCount;

    /** 关联发布内容ID */
    @Schema(description = "关联发布内容ID")
    private String publishId;
}
