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
package vip.xiaonuo.client.modular.messageuser.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 发送消息参数
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
@Getter
@Setter
public class MessageuserAddParam {

    /** 接收者ID */
    @Schema(description = "接收者ID")
    @NotBlank(message = "receiver_id不能为空")
    private String receiver_id;

    /** 消息类型：1-AI推荐，2-用户聊天，3-系统通知 */
    @Schema(description = "类型：1-AI推荐，2-用户聊天，3-系统通知")
    @NotNull(message = "message_type不能为空")
    private Integer message_type;

    /** 消息内容 */
    @Schema(description = "消息内容")
    @NotBlank(message = "content不能为空")
    private String content;
}
