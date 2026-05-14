package vip.xiaonuo.client.modular.publishuser.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * Client publish entity.
 */
@Getter
@Setter
@TableName("api_publish_content")
public class PublishUser {

    @TableId("publish_id")
    @Schema(description = "发布记录ID")
    private String publishId;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private String userId;

    @TableField("publish_type")
    @Schema(description = "发布类型")
    private Integer publishType;

    @TableField("related_id")
    @Schema(description = "关联ID")
    private String relatedId;

    @TableField("audit_status")
    @Schema(description = "审核状态")
    private Integer auditStatus;

    @TableField("audit_opinion")
    @Schema(description = "审核意见")
    private String auditOpinion;

    @TableField("create_time")
    @Schema(description = "提交时间")
    private Date createTime;
}
