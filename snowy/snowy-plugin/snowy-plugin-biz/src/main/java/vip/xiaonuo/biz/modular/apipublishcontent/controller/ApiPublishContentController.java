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
package vip.xiaonuo.biz.modular.apipublishcontent.controller;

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
import vip.xiaonuo.biz.modular.apipublishcontent.entity.ApiPublishContent;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentAddParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentEditParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentIdParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentPageParam;
import vip.xiaonuo.biz.modular.apipublishcontent.service.ApiPublishContentService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 发布内容表控制器
 *
 * @author yy
 * @date  2025/12/02 10:22
 */
@Tag(name = "发布内容表控制器")
@RestController
@Validated
public class ApiPublishContentController {

    @Resource
    private ApiPublishContentService apiPublishContentService;

    /**
     * 获取发布内容表分页
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "获取发布内容表分页")
    @SaCheckPermission("/biz/apipublishcontent/page")
    @GetMapping("/biz/apipublishcontent/page")
    public CommonResult<Page<ApiPublishContent>> page(ApiPublishContentPageParam apiPublishContentPageParam) {
        return CommonResult.data(apiPublishContentService.page(apiPublishContentPageParam));
    }

    /**
     * 添加发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "添加发布内容表")
    @CommonLog("添加发布内容表")
    @SaCheckPermission("/biz/apipublishcontent/add")
    @PostMapping("/biz/apipublishcontent/add")
    public CommonResult<String> add(@RequestBody @Valid ApiPublishContentAddParam apiPublishContentAddParam) {
        apiPublishContentService.add(apiPublishContentAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "编辑发布内容表")
    @CommonLog("编辑发布内容表")
    @SaCheckPermission("/biz/apipublishcontent/edit")
    @PostMapping("/biz/apipublishcontent/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiPublishContentEditParam apiPublishContentEditParam) {
        apiPublishContentService.edit(apiPublishContentEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "删除发布内容表")
    @CommonLog("删除发布内容表")
    @SaCheckPermission("/biz/apipublishcontent/delete")
    @PostMapping("/biz/apipublishcontent/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiPublishContentIdParam> apiPublishContentIdParamList) {
        apiPublishContentService.delete(apiPublishContentIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取发布内容表详情
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "获取发布内容表详情")
    @SaCheckPermission("/biz/apipublishcontent/detail")
    @GetMapping("/biz/apipublishcontent/detail")
    public CommonResult<ApiPublishContent> detail(@Valid ApiPublishContentIdParam apiPublishContentIdParam) {
        return CommonResult.data(apiPublishContentService.detail(apiPublishContentIdParam));
    }

    /**
     * 下载发布内容表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "下载发布内容表导入模板")
    @GetMapping(value = "/biz/apipublishcontent/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiPublishContentService.downloadImportTemplate(response);
    }

    /**
     * 导入发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "导入发布内容表")
    @CommonLog("导入发布内容表")
    @SaCheckPermission("/biz/apipublishcontent/importData")
    @PostMapping("/biz/apipublishcontent/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiPublishContentService.importData(file));
    }

    /**
     * 导出发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    @Operation(summary = "导出发布内容表")
    @SaCheckPermission("/biz/apipublishcontent/exportData")
    @PostMapping(value = "/biz/apipublishcontent/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiPublishContentIdParam> apiPublishContentIdParamList, HttpServletResponse response) throws IOException {
        apiPublishContentService.exportData(apiPublishContentIdParamList, response);
    }
}
