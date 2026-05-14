import request from '@/utils/request'

export default {
    // 获取会话列表
    messageList(data) {
        return request({
            url: '/client/messageuser/list',
            method: 'GET',
            data: data
        })
    },
    // 获取聊天历史
    chatHistory(data) {
        return request({
            url: '/client/messageuser/chatHistory',
            method: 'GET',
            data: data
        })
    },
    // 发送消息
    sendMessage(data) {
        return request({
            url: '/client/messageuser/send',
            method: 'POST',
            data: data
        })
    },
    // AI Agent
    agentQuery(data) {
        return request({
            url: '/client/agent/query',
            method: 'POST',
            data: data,
            timeout: 60000
        })
    },
    agentHistory() {
        return request({
            url: '/client/agent/history',
            method: 'GET'
        })
    },
    agentStatus() {
        return request({
            url: '/client/agent/status',
            method: 'GET'
        })
    }
}
