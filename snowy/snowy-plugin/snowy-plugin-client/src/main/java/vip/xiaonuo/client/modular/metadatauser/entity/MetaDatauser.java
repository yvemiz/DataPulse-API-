/*
 * Copyright [2022] [https://www.xiaonuo.vip]
 *
 * Snowy采用APACHE LICENSE 2.0开源协议，您在使用过程中，需要注意以下几点：
 *
 * 1.请不要删除和修改根目录下的LICENSE文件。
 * 2.请不要删除和修改Snowy源码头部的版权声明。
 * 3.本项目代码可免费商业使用，商业使用请保留源码和相关描述文件的项目出处，作者声明等。
 * 4.分发源码时候，请注明软件出处 https://www.xiaonuo.vip
 * 5.不可二次分发开源参与同类竞品，如有想法可联系团队xiaonuobase@qq.com商议合作。
 * 6.若您的项目无法满足以上几点，需要更多功能代码，获取Snowy商业授权许可，请在官网购买授权，地址为 https://www.xiaonuo.vip
 */
package vip.xiaonuo.client.modular.metadatauser.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * API元数据实体
 *
 * @author TraeAI
 * @date 2026/02/01
 **/
@Getter
@Setter
@TableName("api_metadata")
public class MetaDatauser {

    /** API唯一标识_UUID/自定义字符串 */
    @TableId
    @Schema(description = "API唯一标识_UUID/自定义字符串")
    private String apiId;

    /** api名称 */
    @Schema(description = "api名称")
    private String apiName;

    /** API图片 */
    @Schema(description = "API图片")
    private String img;

    /** API详细描述 */
    @Schema(description = "API详细描述")
    private String description;

    /** API简短描述 */
    @Schema(description = "API简短描述")
    private String shortDesc;

    /** 应用场景 */
    @Schema(description = "应用场景如：适用于电商订单查询场景")
    private String scenarios;

    /** API调用地址 */
    @Schema(description = "API调用地址")
    private String callUrl;

    /** 请求方式 */
    @Schema(description = "请求方式")
    private String requestMethod;

    /** 返回类型 */
    @Schema(description = "返回类型 JSON/XML/HTML等")
    private String responseType;

    /** 请求头说明 JSON格式 */
    @Schema(description = "请求头说明 JSON格式")
    private String requestHeaders;

    /** 请求参数详细说明 JSON格式 */
    @Schema(description = "请求参数详细说明 JSON格式")
    private String requestParams;

    /** 标签数组（如["免费","实时"]） */
    @Schema(description = "标签数组（如[\"免费\",\"实时\"]）")
    private String tags;

    /** 分类ID */
    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "status: 0-pending, 1-online, 2-offline")
    private Integer status;

    @Schema(description = "协议类型：0-REST API，1-MCP Server")
    private Integer protocolType;

    @Schema(description = "subscribe count")
    private Integer subscribeCount;

    @Schema(description = "call count")
    private Integer callCount;

    @Schema(description = "comment count")
    private Integer commentCount;

    @Schema(description = "free flag: 0-paid, 1-free")
    private Integer freeFlag;

    @Schema(description = "price")
    private BigDecimal price;

    @Schema(description = "扩展信息 JSON")
    private String extInfo;
}
