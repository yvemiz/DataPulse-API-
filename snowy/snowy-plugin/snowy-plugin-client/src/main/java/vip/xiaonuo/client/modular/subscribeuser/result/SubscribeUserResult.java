package vip.xiaonuo.client.modular.subscribeuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class SubscribeUserResult {

    @Schema(description = "订阅记录ID")
    private String subscribeId;

    @Schema(description = "API ID")
    private String apiId;

    @Schema(description = "API名称")
    private String apiName;

    @Schema(description = "API图片")
    private String img;

    @Schema(description = "API简介")
    private String shortDesc;

    @Schema(description = "订阅时间")
    private Date subscribeTime;

    @Schema(description = "过期时间")
    private Date expireTime;

    @Schema(description = "订阅状态：0-已过期，1-有效")
    private Integer status;
}
