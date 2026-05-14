package vip.xiaonuo.client.modular.categoryclient.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * API分类实体
 *
 * @author yvemiz
 * @date 2025/12/03
 **/
@Getter
@Setter
@TableName("api_category")
public class CategoryClient {

    /** 分类唯一标识 */
    @TableId
    @Schema(description = "分类唯一标识")
    private String categoryId;

    /** 分类名称 */
    @Schema(description = "分类名称")
    private String categoryName;

    /** 排序权重 */
    @Schema(description = "排序权重")
    private Integer sort;

    // /** 状态：0-禁用，1-启用 */
    // @Schema(description = "状态：0-禁用，1-启用")
    // private Integer status;
}