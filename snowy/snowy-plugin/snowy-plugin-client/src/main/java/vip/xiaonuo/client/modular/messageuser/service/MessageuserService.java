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
package vip.xiaonuo.client.modular.messageuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.messageuser.entity.Messageuser;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserAddParam;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserChatParam;
import vip.xiaonuo.client.modular.messageuser.result.MessageuserResult;

import java.util.List;

/**
 * 消息Service接口
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
public interface MessageuserService extends IService<Messageuser> {

    /**
     * 查询当前用户的消息列表
     *
     * @return 消息列表
     */
    List<MessageuserResult> listMessages();

    /**
     * 查询两者之间的消息记录
     *
     * @param chatParam 聊天参数
     * @return 消息列表
     */
    List<Messageuser> chatHistory(MessageuserChatParam chatParam);

    /**
     * 发送消息
     *
     * @param addParam 发送消息参数
     */
    void send(MessageuserAddParam addParam);
}
