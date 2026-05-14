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
package vip.xiaonuo.client.modular.messageuser.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.client.modular.messageuser.entity.Messageuser;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserAddParam;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserChatParam;
import vip.xiaonuo.client.modular.messageuser.result.MessageuserResult;
import vip.xiaonuo.client.modular.messageuser.service.MessageuserService;

import java.util.List;

/**
 * 消息Controller
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
@Tag(name = "消息管理")
@RestController
@Validated
public class MessageuserController {

    @Resource
    private MessageuserService messageuserService;

    /**
     * 查询当前用户的消息列表
     *
     * @author TraeAI
     * @date 2026/04/08
     **/
    @Operation(summary = "查询当前用户的消息列表")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/messageuser/list")
    public CommonResult<List<MessageuserResult>> list() {
        return CommonResult.data(messageuserService.listMessages());
    }

    /**
     * 查询两者之间的消息记录
     *
     * @author TraeAI
     * @date 2026/04/08
     **/
    @Operation(summary = "查询两者之间的消息记录")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @GetMapping("/client/messageuser/chatHistory")
    public CommonResult<List<Messageuser>> chatHistory(@Validated MessageuserChatParam chatParam) {
        return CommonResult.data(messageuserService.chatHistory(chatParam));
    }

    /**
     * 发送消息
     *
     * @author TraeAI
     * @date 2026/04/08
     **/
    @Operation(summary = "发送消息")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    @PostMapping("/client/messageuser/send")
    public CommonResult<String> send(@RequestBody @Validated MessageuserAddParam addParam) {
        messageuserService.send(addParam);
        return CommonResult.ok();
    }
}
