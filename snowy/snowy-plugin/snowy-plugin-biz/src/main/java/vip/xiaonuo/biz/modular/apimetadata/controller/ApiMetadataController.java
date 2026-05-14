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
package vip.xiaonuo.biz.modular.apimetadata.controller;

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
import vip.xiaonuo.biz.modular.apimetadata.entity.ApiMetadata;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataAddParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataEditParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataIdParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataPageParam;
import vip.xiaonuo.biz.modular.apimetadata.service.ApiMetadataService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * API元数据表控制器
 *
 * @author yy
 * @date  2025/12/02 10:05
 */
@Tag(name = "API元数据表控制器")
@RestController
@Validated
public class ApiMetadataController {

    @Resource
    private ApiMetadataService apiMetadataService;

    /**
     * 获取API元数据表分页
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "获取API元数据表分页")
    @SaCheckPermission("/biz/apimetadata/page")
    @GetMapping("/biz/apimetadata/page")
    public CommonResult<Page<ApiMetadata>> page(ApiMetadataPageParam apiMetadataPageParam) {
        return CommonResult.data(apiMetadataService.page(apiMetadataPageParam));
    }

    /**
     * 添加API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "添加API元数据表")
    @CommonLog("添加API元数据表")
    @SaCheckPermission("/biz/apimetadata/add")
    @PostMapping("/biz/apimetadata/add")
    public CommonResult<String> add(@RequestBody @Valid ApiMetadataAddParam apiMetadataAddParam) {
        apiMetadataService.add(apiMetadataAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "编辑API元数据表")
    @CommonLog("编辑API元数据表")
    @SaCheckPermission("/biz/apimetadata/edit")
    @PostMapping("/biz/apimetadata/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiMetadataEditParam apiMetadataEditParam) {
        apiMetadataService.edit(apiMetadataEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "删除API元数据表")
    @CommonLog("删除API元数据表")
    @SaCheckPermission("/biz/apimetadata/delete")
    @PostMapping("/biz/apimetadata/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiMetadataIdParam> apiMetadataIdParamList) {
        apiMetadataService.delete(apiMetadataIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取API元数据表详情
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "获取API元数据表详情")
    @SaCheckPermission("/biz/apimetadata/detail")
    @GetMapping("/biz/apimetadata/detail")
    public CommonResult<ApiMetadata> detail(@Valid ApiMetadataIdParam apiMetadataIdParam) {
        return CommonResult.data(apiMetadataService.detail(apiMetadataIdParam));
    }

    /**
     * 下载API元数据表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "下载API元数据表导入模板")
    @GetMapping(value = "/biz/apimetadata/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiMetadataService.downloadImportTemplate(response);
    }

    /**
     * 导入API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "导入API元数据表")
    @CommonLog("导入API元数据表")
    @SaCheckPermission("/biz/apimetadata/importData")
    @PostMapping("/biz/apimetadata/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiMetadataService.importData(file));
    }

    /**
     * 导出API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    @Operation(summary = "导出API元数据表")
    @SaCheckPermission("/biz/apimetadata/exportData")
    @PostMapping(value = "/biz/apimetadata/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiMetadataIdParam> apiMetadataIdParamList, HttpServletResponse response) throws IOException {
        apiMetadataService.exportData(apiMetadataIdParamList, response);
    }
}
