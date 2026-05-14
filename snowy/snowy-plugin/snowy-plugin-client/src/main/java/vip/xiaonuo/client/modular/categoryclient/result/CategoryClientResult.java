package vip.xiaonuo.client.modular.categoryclient.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * API分类查询结果
 *
 * @author yvemiz
 * @date 2025/12/03
 **/
@Getter
@Setter
public class CategoryClientResult {

    /** 分类唯一标识 */
    @Schema(description = "分类唯一标识")
    private String categoryId;

    /** 分类名称（作为label） */
    @Schema(description = "分类名称")
    private String label;
}