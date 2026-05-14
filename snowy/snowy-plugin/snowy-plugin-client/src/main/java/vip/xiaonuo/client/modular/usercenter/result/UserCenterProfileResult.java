package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserCenterProfileResult {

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

    @Schema(description = "个性签名")
    private String signature;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "毕业院校")
    private String college;

    @Schema(description = "学历")
    private String education;

    @Schema(description = "创建时间")
    private Date createTime;
}
