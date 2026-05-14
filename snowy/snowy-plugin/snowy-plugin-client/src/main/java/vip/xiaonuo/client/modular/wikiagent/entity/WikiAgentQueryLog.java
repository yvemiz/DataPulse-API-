package vip.xiaonuo.client.modular.wikiagent.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * Agent查询日志表实体
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
@TableName("api_agent_query_log")
public class WikiAgentQueryLog {

    /** 查询记录ID */
    @TableId
    @Schema(description = "查询记录ID")
    private String queryId;

    /** 用户ID */
    @Schema(description = "用户ID")
    private String userId;

    /** 用户问题 */
    @Schema(description = "用户问题")
    private String queryText;

    /** LLM回答 */
    @Schema(description = "LLM回答")
    private String answerText;

    /** 引用的wiki文件列表（JSON数组） */
    @Schema(description = "引用的wiki文件列表")
    private String wikiFilesRead;

    /** 响应状态：0-处理中，1-成功，2-失败 */
    @Schema(description = "响应状态")
    private Integer responseStatus;

    /** 错误信息 */
    @Schema(description = "错误信息")
    private String errorMessage;

    /** 响应耗时（毫秒） */
    @Schema(description = "响应耗时")
    private Integer latencyMs;

    /** 查询时间 */
    @Schema(description = "查询时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
