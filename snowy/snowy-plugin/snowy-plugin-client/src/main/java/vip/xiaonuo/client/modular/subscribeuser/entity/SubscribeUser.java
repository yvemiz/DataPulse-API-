package vip.xiaonuo.client.modular.subscribeuser.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@TableName("api_user_subscribe")
public class SubscribeUser {

    @TableId("subscribe_id")
    @Schema(description = "订阅记录ID")
    private String subscribeId;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private String userId;

    @TableField("api_id")
    @Schema(description = "API ID")
    private String apiId;

    @TableField("subscribe_time")
    @Schema(description = "订阅时间")
    private Date subscribeTime;

    @TableField("expire_time")
    @Schema(description = "过期时间")
    private Date expireTime;

    @TableField("status")
    @Schema(description = "订阅状态：0-已过期，1-有效")
    private Integer status;
}
