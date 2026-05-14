package vip.xiaonuo.client.modular.wikiagent.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * Wiki摄入日志表实体
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
@TableName("api_wiki_ingest_log")
public class WikiIngestLog {

    /** 摄入记录ID */
    @TableId
    @Schema(description = "摄入记录ID")
    private String ingestId;

    /** 来源类型：API / FORUM_POST */
    @Schema(description = "来源类型：API / FORUM_POST")
    private String sourceType;

    /** 来源ID（apiId或postId） */
    @Schema(description = "来源ID")
    private String sourceId;

    /** 生成的wiki文件名 */
    @Schema(description = "生成的wiki文件名")
    private String wikiFileName;

    /** 摄入状态：0-失败，1-成功 */
    @Schema(description = "摄入状态：0-失败，1-成功")
    private Integer ingestStatus;

    /** 错误信息 */
    @Schema(description = "错误信息")
    private String errorMessage;

    /** 摄入时间 */
    @Schema(description = "摄入时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
