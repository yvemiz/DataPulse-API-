package vip.xiaonuo.client.modular.userhome.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserHomeDetailResult {

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "签名")
    private String signature;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "学校")
    private String college;

    @Schema(description = "学历")
    private String education;

    @Schema(description = "注册时间")
    private Date createTime;

    @Schema(description = "已通过审核的API数量")
    private Long apiCount;

    @Schema(description = "已通过审核的帖子数量")
    private Long postCount;

    @Schema(description = "评论数量")
    private Long commentCount;

    @Schema(description = "是否为当前登录用户自己")
    private Boolean isSelf;

    @Schema(description = "是否允许发起聊天")
    private Boolean canChat;

    @Schema(description = "聊天对象ID，前端发送消息和查询聊天记录使用")
    private String chatUserId;
}
