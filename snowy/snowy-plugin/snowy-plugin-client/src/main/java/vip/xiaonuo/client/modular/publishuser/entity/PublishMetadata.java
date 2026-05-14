package vip.xiaonuo.client.modular.publishuser.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Metadata entity for create-and-submit flow.
 */
@Getter
@Setter
@TableName("api_metadata")
public class PublishMetadata {

    @TableId("api_id")
    @Schema(description = "API ID")
    private String apiId;

    @TableField("api_name")
    private String apiName;

    @TableField("category_id")
    private String categoryId;

    @TableField("img")
    private String img;

    @TableField("description")
    private String description;

    @TableField("short_desc")
    private String shortDesc;

    @TableField("scenarios")
    private String scenarios;

    @TableField("call_url")
    private String callUrl;

    @TableField("request_method")
    private String requestMethod;

    @TableField("response_type")
    private String responseType;

    @TableField("request_headers")
    private String requestHeaders;

    @TableField("request_params")
    private String requestParams;

    @TableField("tags")
    private String tags;

    @TableField("params")
    private String params;

    @TableField("status")
    private Integer status;

    @TableField("protocol_type")
    private Integer protocolType;

    @TableField("subscribe_count")
    private Integer subscribeCount;

    @TableField("call_count")
    private Integer callCount;

    @TableField("comment_count")
    private Integer commentCount;

    @TableField("free_flag")
    private Integer freeFlag;

    @TableField("price")
    private BigDecimal price;

    @TableField("publish_id")
    private String publishId;

    @TableField("ext_info")
    private String extInfo;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;
}
