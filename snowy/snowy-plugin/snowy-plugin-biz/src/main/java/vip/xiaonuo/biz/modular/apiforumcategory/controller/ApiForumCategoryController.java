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
package vip.xiaonuo.biz.modular.apiforumcategory.controller;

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
import vip.xiaonuo.biz.modular.apiforumcategory.entity.ApiForumCategory;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryAddParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryEditParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryIdParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryPageParam;
import vip.xiaonuo.biz.modular.apiforumcategory.service.ApiForumCategoryService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 论坛分类表控制器
 *
 * @author yy
 * @date  2025/12/02 10:15
 */
@Tag(name = "论坛分类表控制器")
@RestController
@Validated
public class ApiForumCategoryController {

    @Resource
    private ApiForumCategoryService apiForumCategoryService;

    /**
     * 获取论坛分类表分页
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "获取论坛分类表分页")
    @SaCheckPermission("/biz/apiforumcategory/page")
    @GetMapping("/biz/apiforumcategory/page")
    public CommonResult<Page<ApiForumCategory>> page(ApiForumCategoryPageParam apiForumCategoryPageParam) {
        return CommonResult.data(apiForumCategoryService.page(apiForumCategoryPageParam));
    }

    /**
     * 添加论坛分类表
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "添加论坛分类表")
    @CommonLog("添加论坛分类表")
    @SaCheckPermission("/biz/apiforumcategory/add")
    @PostMapping("/biz/apiforumcategory/add")
    public CommonResult<String> add(@RequestBody @Valid ApiForumCategoryAddParam apiForumCategoryAddParam) {
        apiForumCategoryService.add(apiForumCategoryAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑论坛分类表
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "编辑论坛分类表")
    @CommonLog("编辑论坛分类表")
    @SaCheckPermission("/biz/apiforumcategory/edit")
    @PostMapping("/biz/apiforumcategory/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiForumCategoryEditParam apiForumCategoryEditParam) {
        apiForumCategoryService.edit(apiForumCategoryEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除论坛分类表
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "删除论坛分类表")
    @CommonLog("删除论坛分类表")
    @SaCheckPermission("/biz/apiforumcategory/delete")
    @PostMapping("/biz/apiforumcategory/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiForumCategoryIdParam> apiForumCategoryIdParamList) {
        apiForumCategoryService.delete(apiForumCategoryIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取论坛分类表详情
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "获取论坛分类表详情")
    @SaCheckPermission("/biz/apiforumcategory/detail")
    @GetMapping("/biz/apiforumcategory/detail")
    public CommonResult<ApiForumCategory> detail(@Valid ApiForumCategoryIdParam apiForumCategoryIdParam) {
        return CommonResult.data(apiForumCategoryService.detail(apiForumCategoryIdParam));
    }

    /**
     * 下载论坛分类表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "下载论坛分类表导入模板")
    @GetMapping(value = "/biz/apiforumcategory/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiForumCategoryService.downloadImportTemplate(response);
    }

    /**
     * 导入论坛分类表
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "导入论坛分类表")
    @CommonLog("导入论坛分类表")
    @SaCheckPermission("/biz/apiforumcategory/importData")
    @PostMapping("/biz/apiforumcategory/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiForumCategoryService.importData(file));
    }

    /**
     * 导出论坛分类表
     *
     * @author yy
     * @date  2025/12/02 10:15
     */
    @Operation(summary = "导出论坛分类表")
    @SaCheckPermission("/biz/apiforumcategory/exportData")
    @PostMapping(value = "/biz/apiforumcategory/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiForumCategoryIdParam> apiForumCategoryIdParamList, HttpServletResponse response) throws IOException {
        apiForumCategoryService.exportData(apiForumCategoryIdParamList, response);
    }
}
