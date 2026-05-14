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
package vip.xiaonuo.client.modular.messageuser.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 消息实体
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
@Getter
@Setter
@TableName("api_message")
public class Messageuser {

    /** 消息唯一标识 */
    @TableId
    @Schema(description = "消息唯一标识")
    private String messageId;

    /** 发送者ID（空字符串表示系统/AI） */
    @Schema(description = "发送者ID（空字符串表示系统/AI）")
    private String senderId;

    /** 接收者ID */
    @Schema(description = "接收者ID")
    private String receiverId;

    /** 类型：1-AI推荐，2-用户聊天，3-系统通知 */
    @Schema(description = "类型：1-AI推荐，2-用户聊天，3-系统通知")
    private Integer messageType;

    /** 消息内容 */
    @Schema(description = "消息内容")
    private String content;

    /** 发送时间 */
    @Schema(description = "发送时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 是否已读：0-未读，1-已读 */
    @Schema(description = "是否已读：0-未读，1-已读")
    private Integer isRead;
}
