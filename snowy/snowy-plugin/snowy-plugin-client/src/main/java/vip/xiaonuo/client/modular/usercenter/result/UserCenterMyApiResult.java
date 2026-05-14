package vip.xiaonuo.client.modular.usercenter.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class UserCenterMyApiResult {

    @Schema(description = "API ID")
    private String apiId;

    @Schema(description = "API名称")
    private String apiName;

    @Schema(description = "图片")
    private String img;

    @Schema(description = "简介")
    private String shortDesc;

    @Schema(description = "category ID")
    private String categoryId;

    @Schema(description = "description")
    private String description;

    @Schema(description = "scenarios")
    private String scenarios;

    @Schema(description = "call URL")
    private String callUrl;

    @Schema(description = "request method")
    private String requestMethod;

    @Schema(description = "response type")
    private String responseType;

    @Schema(description = "request headers")
    private String requestHeaders;

    @Schema(description = "request params")
    private String requestParams;

    @Schema(description = "tags")
    private String tags;

    @Schema(description = "params")
    private String params;

    @Schema(description = "free flag")
    private Integer freeFlag;

    @Schema(description = "ext info")
    private String extInfo;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "发布记录ID")
    private String publishId;

    @Schema(description = "审核状态")
    private Integer auditStatus;

    @Schema(description = "审核意见")
    private String auditOpinion;

    @Schema(description = "订阅数")
    private Integer subscribeCount;

    @Schema(description = "调用数")
    private Integer callCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "price")
    private BigDecimal price;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "update time")
    private Date updateTime;
}
