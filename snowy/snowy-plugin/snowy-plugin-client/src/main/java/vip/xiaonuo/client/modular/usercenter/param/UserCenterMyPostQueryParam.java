package vip.xiaonuo.client.modular.usercenter.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterMyPostQueryParam {

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "审核状态")
    private Integer auditStatus;
}
