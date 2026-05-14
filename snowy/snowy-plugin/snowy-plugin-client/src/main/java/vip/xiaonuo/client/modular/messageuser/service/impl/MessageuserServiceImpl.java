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
package vip.xiaonuo.client.modular.messageuser.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.messageuser.entity.Messageuser;
import vip.xiaonuo.client.modular.messageuser.mapper.MessageuserMapper;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserAddParam;
import vip.xiaonuo.client.modular.messageuser.param.MessageuserChatParam;
import vip.xiaonuo.client.modular.messageuser.result.MessageuserResult;
import vip.xiaonuo.client.modular.messageuser.service.MessageuserService;
import vip.xiaonuo.client.modular.user.entity.ClientUser;
import vip.xiaonuo.client.modular.user.service.ClientUserService;
import vip.xiaonuo.common.exception.CommonException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息Service接口实现类
 *
 * @author TraeAI
 * @date 2026/04/08
 **/
@Service
public class MessageuserServiceImpl extends ServiceImpl<MessageuserMapper, Messageuser> implements MessageuserService {

    @Resource
    private ClientUserService clientUserService;

    @Override
    public List<MessageuserResult> listMessages() {
        String currentUserId = StpClientUtil.getLoginIdAsString();

        // 1. 查询所有与当前用户相关的消息
        LambdaQueryWrapper<Messageuser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper.eq(Messageuser::getSenderId, currentUserId)
                .or()
                .eq(Messageuser::getReceiverId, currentUserId));
        queryWrapper.orderByDesc(Messageuser::getCreateTime);

        List<Messageuser> allMessages = this.list(queryWrapper);

        if (CollectionUtil.isEmpty(allMessages)) {
            return CollectionUtil.newArrayList();
        }

        // 2. 按聊天对象分组并提取最新一条记录
        // 聊天对象的ID可能是senderId也可能是receiverId
        Map<String, Messageuser> lastMessageMap = new LinkedHashMap<>();
        for (Messageuser msg : allMessages) {
            String otherPartyId = msg.getSenderId().equals(currentUserId) ? msg.getReceiverId() : msg.getSenderId();
            // 如果是系统/AI消息，senderId可能为空字符串，这里统一定义一个标识
            if (StrUtil.isBlank(otherPartyId)) {
                otherPartyId = "SYSTEM_AI";
            }
            
            if (!lastMessageMap.containsKey(otherPartyId)) {
                lastMessageMap.put(otherPartyId, msg);
            }
        }

        // 3. 统计未读数量（仅统计当前用户作为接收者且未读的消息）
        Map<String, Long> unreadCountMap = allMessages.stream()
                .filter(msg -> msg.getReceiverId().equals(currentUserId) && msg.getIsRead() == 0)
                .collect(Collectors.groupingBy(msg -> {
                    String senderId = msg.getSenderId();
                    return StrUtil.isBlank(senderId) ? "SYSTEM_AI" : senderId;
                }, Collectors.counting()));

        // 4. 获取所有聊天对象的用户信息
        Set<String> otherUserIds = lastMessageMap.keySet().stream()
                .filter(id -> !"SYSTEM_AI".equals(id))
                .collect(Collectors.toSet());

        Map<String, ClientUser> userMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(otherUserIds)) {
            List<ClientUser> clientUsers = clientUserService.list(new LambdaQueryWrapper<ClientUser>()
                    .in(ClientUser::getId, otherUserIds)
                    .select(ClientUser::getId, ClientUser::getNickname, ClientUser::getAvatar));
            if (CollectionUtil.isNotEmpty(clientUsers)) {
                userMap = clientUsers.stream().collect(Collectors.toMap(ClientUser::getId, user -> user));
            }
        }

        // 5. 组装结果
        List<MessageuserResult> resultList = new ArrayList<>();
        for (Map.Entry<String, Messageuser> entry : lastMessageMap.entrySet()) {
            String otherPartyId = entry.getKey();
            Messageuser lastMsg = entry.getValue();

            MessageuserResult result = new MessageuserResult();
            result.setChat_id(otherPartyId);
            result.setMessage_type(lastMsg.getMessageType());
            result.setNot_read_count(unreadCountMap.getOrDefault(otherPartyId, 0L));
            result.setLastMessage(lastMsg.getContent());
            result.setLastTime(DateUtil.formatDateTime(lastMsg.getCreateTime()));

            if ("SYSTEM_AI".equals(otherPartyId)) {
                result.setChat_name("系统/AI消息");
                result.setChat_avatar(""); // 可以设置一个默认系统头像URL
            } else {
                ClientUser user = userMap.get(otherPartyId);
                if (user != null) {
                    result.setChat_name(user.getNickname());
                    result.setChat_avatar(user.getAvatar());
                } else {
                    result.setChat_name("未知用户");
                }
            }
            resultList.add(result);
        }

        return resultList;
    }

    @Override
    public List<Messageuser> chatHistory(MessageuserChatParam chatParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        String otherPartyId = chatParam.getReceiver_id();
        validateChatTarget(currentUserId, otherPartyId);

        // 1. 查询两者之间的聊天记录
        LambdaQueryWrapper<Messageuser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper.and(w -> w.eq(Messageuser::getSenderId, currentUserId).eq(Messageuser::getReceiverId, otherPartyId))
                .or(w -> w.eq(Messageuser::getSenderId, otherPartyId).eq(Messageuser::getReceiverId, currentUserId)));
        
        // 2. 按时间升序排序
        queryWrapper.orderByAsc(Messageuser::getCreateTime);

        queryWrapper.orderByAsc(Messageuser::getCreateTime);
        List<Messageuser> chatHistory = this.list(queryWrapper);

        // 3. 将对方发给我的未读消息标记为已读
        List<Messageuser> unreadMessages = chatHistory.stream()
                .filter(msg -> msg.getReceiverId().equals(currentUserId) && msg.getIsRead() == 0)
                .collect(Collectors.toList());
        
        if (CollectionUtil.isNotEmpty(unreadMessages)) {
            unreadMessages.forEach(msg -> msg.setIsRead(1));
            this.updateBatchById(unreadMessages);
        }

        return chatHistory;
    }

    @Override
    public void send(MessageuserAddParam addParam) {
        String currentUserId = StpClientUtil.getLoginIdAsString();
        validateChatTarget(currentUserId, addParam.getReceiver_id());
        
        Messageuser messageuser = new Messageuser();
        messageuser.setSenderId(currentUserId);
        messageuser.setReceiverId(addParam.getReceiver_id());
        messageuser.setMessageType(addParam.getMessage_type());
        messageuser.setContent(addParam.getContent());
        messageuser.setIsRead(0);
        
        this.save(messageuser);
    }

    private void validateChatTarget(String currentUserId, String receiverId) {
        if (ObjectUtil.equal(currentUserId, receiverId)) {
            throw new CommonException("Cannot chat with yourself");
        }
        ClientUser receiver = clientUserService.getById(receiverId);
        if (ObjectUtil.isEmpty(receiver)) {
            throw new CommonException("Receiver does not exist");
        }
    }
}
