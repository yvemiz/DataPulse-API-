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
package vip.xiaonuo.client.modular.commentuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * API评论结果
 *
 * @author TraeAI
 * @date 2026/02/02
 **/
@Getter
@Setter
public class CommentuserResult {

    /** 评论唯一标识 */
    @Schema(description = "评论唯一标识")
    private String commentId;

    /** 关联API ID */
    @Schema(description = "关联API ID")
    private String apiId;

    /** 关联用户ID */
    @Schema(description = "关联用户ID")
    private String userId;

    /** 父评论ID 空字符串表示根评论 */
    @Schema(description = "父评论ID 空字符串表示根评论")
    private String parentId;

    /** 评论内容 */
    @Schema(description = "评论内容")
    private String content;

    /** 评论时间 */
    @Schema(description = "评论时间")
    private Date createTime;

    /** 点赞数 */
    @Schema(description = "点赞数")
    private Integer likeCount;

    /** 用户昵称 */
    @Schema(description = "用户昵称")
    private String nickname;

    /** 用户头像 */
    @Schema(description = "用户头像")
    private String avatar;

    /** 当前用户是否已点赞 */
    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;
}
