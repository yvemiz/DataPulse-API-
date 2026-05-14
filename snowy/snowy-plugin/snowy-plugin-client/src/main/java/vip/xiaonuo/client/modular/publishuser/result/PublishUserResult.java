package vip.xiaonuo.client.modular.publishuser.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Publish result.
 */
@Getter
@Setter
public class PublishUserResult {

    @Schema(description = "发布记录ID")
    private String publishId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "发布类型")
    private Integer publishType;

    @Schema(description = "关联ID")
    private String relatedId;

    @Schema(description = "审核状态")
    private Integer auditStatus;

    @Schema(description = "审核意见")
    private String auditOpinion;

    @Schema(description = "提交时间")
    private Date createTime;

    @Schema(description = "API名称")
    private String apiName;

    @Schema(description = "API图片")
    private String img;

    @Schema(description = "API简介")
    private String shortDesc;

    @Schema(description = "API描述")
    private String description;

    @Schema(description = "price")
    private BigDecimal price;
}
