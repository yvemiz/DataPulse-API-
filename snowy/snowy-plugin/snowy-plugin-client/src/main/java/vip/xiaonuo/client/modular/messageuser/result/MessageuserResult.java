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
package vip.xiaonuo.client.modular.messageuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 消息结果类
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
@Getter
@Setter
public class MessageuserResult {

    /** 对方ID */
    @Schema(description = "对方ID")
    private String chat_id;

    /** 对方头像 */
    @Schema(description = "对方头像")
    private String chat_avatar;

    /** 对方名称 */
    @Schema(description = "对方名称")
    private String chat_name;

    /** 消息类型 */
    @Schema(description = "消息类型")
    private Integer message_type;

    /** 未读消息数量 */
    @Schema(description = "未读消息数量")
    private Long not_read_count;

    /** 最后一条消息内容 */
    @Schema(description = "最后一条消息内容")
    private String lastMessage;

    /** 最后一次交流时间 */
    @Schema(description = "最后一次交流时间")
    private String lastTime;
}
