package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserCenterMySubscribeResult {

    @Schema(description = "订阅ID")
    private String subscribeId;

    @Schema(description = "API ID")
    private String apiId;

    @Schema(description = "API名称")
    private String apiName;

    @Schema(description = "图片")
    private String img;

    @Schema(description = "简介")
    private String shortDesc;

    @Schema(description = "订阅时间")
    private Date subscribeTime;

    @Schema(description = "过期时间")
    private Date expireTime;

    @Schema(description = "状态")
    private Integer status;
}
