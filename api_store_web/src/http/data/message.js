import axios from "../axios";

/**
 * 获取消息列表
 * @param {Object} data 
 * @returns 
 */
export const messageList = (data) => {
    return axios({
        url: '/client/messageuser/list',
        method: 'get',
        params: data
    })
}

/**
 * 获取聊天历史记录
 * @param {Object} data { receiver_id }
 * @returns 
 */
export const chatHistory = (data) => {
    return axios({
        url: '/client/messageuser/chatHistory',
        method: 'get',
        params: data
    })
}

/**
 * 发送消息
 * @param {Object} data { receiver_id, message_type, content }
 * @returns
 */
export const sendMessage = (data) => {
    return axios({
        url: '/client/messageuser/send',
        method: 'post',
        data: data
    })
}

/**
 * 向AI Agent发送查询
 * @param {Object} data { query: string }
 * @returns
 */
export const agentQuery = (data) => {
    return axios({
        url: '/client/agent/query',
        method: 'post',
        data: data,
        timeout: 60000
    })
}

/**
 * 获取AI Agent状态
 * @returns
 */
export const agentStatus = () => {
    return axios({
        url: '/client/agent/status',
        method: 'get'
    })
}

/**
 * 获取AI Agent历史查询记录
 * @returns
 */
export const agentHistory = () => {
    return axios({
        url: '/client/agent/history',
        method: 'get'
    })
}