package vip.xiaonuo.client.modular.wikiagent.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Agent历史查询结果
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
public class AgentHistoryResult {

    /** 查询记录ID */
    @Schema(description = "查询记录ID")
    private String queryId;

    /** 用户问题 */
    @Schema(description = "用户问题")
    private String queryText;

    /** LLM回答 */
    @Schema(description = "LLM回答")
    private String answerText;

    /** 引用来源列表（每个元素包含 title 和可选的 id） */
    @Schema(description = "引用来源")
    private List<Map<String, String>> citations;

    /** 查询时间 */
    @Schema(description = "查询时间")
    private Date createTime;
}
