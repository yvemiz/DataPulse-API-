package vip.xiaonuo.client.modular.usercenter.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@TableName("api_user_subscribe")
public class UserCenterApiSubscribe {

    @TableId("subscribe_id")
    private String subscribeId;

    private String userId;

    private String apiId;

    private Date subscribeTime;

    private Date expireTime;

    private Integer status;
}
