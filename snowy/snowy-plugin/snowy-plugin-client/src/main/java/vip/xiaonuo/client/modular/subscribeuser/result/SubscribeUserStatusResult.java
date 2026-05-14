package vip.xiaonuo.client.modular.subscribeuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscribeUserStatusResult {

    @Schema(description = "API ID")
    private String apiId;

    @Schema(description = "是否已订阅")
    private Boolean subscribed;

    @Schema(description = "订阅状态：0-已过期，1-有效")
    private Integer status;

    @Schema(description = "whether the current user can call this API")
    private Boolean canCall;

    @Schema(description = "permission reason")
    private String reason;
}
