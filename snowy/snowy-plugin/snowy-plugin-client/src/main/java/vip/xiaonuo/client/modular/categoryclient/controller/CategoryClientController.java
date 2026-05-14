package vip.xiaonuo.client.modular.categoryclient.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.client.modular.categoryclient.result.CategoryClientResult;
import vip.xiaonuo.client.modular.categoryclient.service.CategoryClientService;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * API分类控制器
 *
 * @author yvemiz
 * @date 2025/12/03
 */
@Tag(name = "API分类控制器")
@RestController
@Validated
public class CategoryClientController {

    @Resource
    private CategoryClientService categoryClientService;

    /**
     * 获取API分类列表
     *
     * @author yvemiz
     * @date 2025/12/03
     */
    @Operation(summary = "获取API分类列表")
    @GetMapping("/client/categoryclient/list")
    public CommonResult<List<CategoryClientResult>> list() {
        return CommonResult.data(categoryClientService.getCategoryList());
    }
}
