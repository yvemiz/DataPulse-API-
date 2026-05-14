package vip.xiaonuo.client.modular.wikiagent.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Agent查询参数
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
public class AgentQueryParam {

    /** 用户问题 */
    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "query不能为空")
    private String query;
}
