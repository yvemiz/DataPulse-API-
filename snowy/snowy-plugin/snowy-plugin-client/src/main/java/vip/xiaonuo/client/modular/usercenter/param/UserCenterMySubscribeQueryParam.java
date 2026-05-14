package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterMySubscribeQueryParam {

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "订阅状态")
    private Integer status;
}
