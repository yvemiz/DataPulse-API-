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
package vip.xiaonuo.biz.modular.apicategory.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.common.annotation.CommonLog;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.biz.modular.apicategory.entity.ApiCategory;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryAddParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryEditParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryIdParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryPageParam;
import vip.xiaonuo.biz.modular.apicategory.service.ApiCategoryService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * API分类表控制器
 *
 * @author yy
 * @date  2025/12/02 10:01
 */
@Tag(name = "API分类表控制器")
@RestController
@Validated
public class ApiCategoryController {

    @Resource
    private ApiCategoryService apiCategoryService;

    /**
     * 获取API分类表分页
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "获取API分类表分页")
    @SaCheckPermission("/biz/apicategory/page")
    @GetMapping("/biz/apicategory/page")
    public CommonResult<Page<ApiCategory>> page(ApiCategoryPageParam apiCategoryPageParam) {
        return CommonResult.data(apiCategoryService.page(apiCategoryPageParam));
    }

    /**
     * 添加API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "添加API分类表")
    @CommonLog("添加API分类表")
    @SaCheckPermission("/biz/apicategory/add")
    @PostMapping("/biz/apicategory/add")
    public CommonResult<String> add(@RequestBody @Valid ApiCategoryAddParam apiCategoryAddParam) {
        apiCategoryService.add(apiCategoryAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "编辑API分类表")
    @CommonLog("编辑API分类表")
    @SaCheckPermission("/biz/apicategory/edit")
    @PostMapping("/biz/apicategory/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiCategoryEditParam apiCategoryEditParam) {
        apiCategoryService.edit(apiCategoryEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "删除API分类表")
    @CommonLog("删除API分类表")
    @SaCheckPermission("/biz/apicategory/delete")
    @PostMapping("/biz/apicategory/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiCategoryIdParam> apiCategoryIdParamList) {
        apiCategoryService.delete(apiCategoryIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取API分类表详情
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "获取API分类表详情")
    @SaCheckPermission("/biz/apicategory/detail")
    @GetMapping("/biz/apicategory/detail")
    public CommonResult<ApiCategory> detail(@Valid ApiCategoryIdParam apiCategoryIdParam) {
        return CommonResult.data(apiCategoryService.detail(apiCategoryIdParam));
    }

    /**
     * 下载API分类表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "下载API分类表导入模板")
    @GetMapping(value = "/biz/apicategory/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiCategoryService.downloadImportTemplate(response);
    }

    /**
     * 导入API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "导入API分类表")
    @CommonLog("导入API分类表")
    @SaCheckPermission("/biz/apicategory/importData")
    @PostMapping("/biz/apicategory/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiCategoryService.importData(file));
    }

    /**
     * 导出API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    @Operation(summary = "导出API分类表")
    @SaCheckPermission("/biz/apicategory/exportData")
    @PostMapping(value = "/biz/apicategory/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiCategoryIdParam> apiCategoryIdParamList, HttpServletResponse response) throws IOException {
        apiCategoryService.exportData(apiCategoryIdParamList, response);
    }
}
