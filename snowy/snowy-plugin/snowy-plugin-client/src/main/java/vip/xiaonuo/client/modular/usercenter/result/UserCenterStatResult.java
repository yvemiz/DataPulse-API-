package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCenterStatResult {

    @Schema(description = "API数量")
    private Long apiCount;

    @Schema(description = "帖子数量")
    private Long postCount;

    @Schema(description = "订阅数量")
    private Long subscribeCount;

    @Schema(description = "评论数量")
    private Long commentCount;
}
