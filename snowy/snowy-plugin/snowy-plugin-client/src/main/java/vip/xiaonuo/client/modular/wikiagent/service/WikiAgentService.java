package vip.xiaonuo.client.modular.wikiagent.service;

import vip.xiaonuo.client.modular.wikiagent.result.AgentHistoryResult;
import vip.xiaonuo.client.modular.wikiagent.result.AgentQueryResult;

/**
 * Wiki Agent服务接口
 *
 * @author yy
 * @date  2026/05/04
 **/
public interface WikiAgentService {

    /**
     * 向AI Agent发送查询
     *
     * @param userId 当前用户ID
     * @param query 用户问题
     * @return 查询结果（回答 + 引用）
     */
    AgentQueryResult query(String userId, String query);

    /**
     * 获取Agent状态
     *
     * @return 状态信息
     */
    java.util.Map<String, Object> getStatus();

    /**
     * 获取AI Agent历史查询记录
     *
     * @param userId 当前用户ID
     * @return 历史查询列表
     */
    java.util.List<AgentHistoryResult> getHistory(String userId);

    /**
     * 执行Wiki摄入（增量）
     */
    void runIngest();

    /**
     * 执行Wiki Lint检查
     */
    void runLint();
}
