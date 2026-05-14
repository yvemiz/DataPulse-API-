package vip.xiaonuo.client.modular.wikiagent.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.Map;

/**
 * Agent查询结果
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
public class AgentQueryResult {

    /** LLM回答 */
    @Schema(description = "回答内容")
    private String answer;

    /** 引用来源列表（每个元素包含 title 和可选的 id） */
    @Schema(description = "引用来源")
    private List<Map<String, String>> citations;
}
