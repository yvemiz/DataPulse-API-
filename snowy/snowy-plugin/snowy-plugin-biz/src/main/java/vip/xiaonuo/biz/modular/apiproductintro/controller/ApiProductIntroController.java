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
package vip.xiaonuo.biz.modular.apiproductintro.controller;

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
import vip.xiaonuo.biz.modular.apiproductintro.entity.ApiProductIntro;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroAddParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroEditParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroIdParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroPageParam;
import vip.xiaonuo.biz.modular.apiproductintro.service.ApiProductIntroService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 产品介绍表控制器
 *
 * @author yy
 * @date  2025/12/02 10:25
 */
@Tag(name = "产品介绍表控制器")
@RestController
@Validated
public class ApiProductIntroController {

    @Resource
    private ApiProductIntroService apiProductIntroService;

    /**
     * 获取产品介绍表分页
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "获取产品介绍表分页")
    @SaCheckPermission("/biz/apiproductintro/page")
    @GetMapping("/biz/apiproductintro/page")
    public CommonResult<Page<ApiProductIntro>> page(ApiProductIntroPageParam apiProductIntroPageParam) {
        return CommonResult.data(apiProductIntroService.page(apiProductIntroPageParam));
    }

    /**
     * 添加产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "添加产品介绍表")
    @CommonLog("添加产品介绍表")
    @SaCheckPermission("/biz/apiproductintro/add")
    @PostMapping("/biz/apiproductintro/add")
    public CommonResult<String> add(@RequestBody @Valid ApiProductIntroAddParam apiProductIntroAddParam) {
        apiProductIntroService.add(apiProductIntroAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "编辑产品介绍表")
    @CommonLog("编辑产品介绍表")
    @SaCheckPermission("/biz/apiproductintro/edit")
    @PostMapping("/biz/apiproductintro/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiProductIntroEditParam apiProductIntroEditParam) {
        apiProductIntroService.edit(apiProductIntroEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "删除产品介绍表")
    @CommonLog("删除产品介绍表")
    @SaCheckPermission("/biz/apiproductintro/delete")
    @PostMapping("/biz/apiproductintro/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiProductIntroIdParam> apiProductIntroIdParamList) {
        apiProductIntroService.delete(apiProductIntroIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取产品介绍表详情
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "获取产品介绍表详情")
    @SaCheckPermission("/biz/apiproductintro/detail")
    @GetMapping("/biz/apiproductintro/detail")
    public CommonResult<ApiProductIntro> detail(@Valid ApiProductIntroIdParam apiProductIntroIdParam) {
        return CommonResult.data(apiProductIntroService.detail(apiProductIntroIdParam));
    }

    /**
     * 下载产品介绍表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "下载产品介绍表导入模板")
    @GetMapping(value = "/biz/apiproductintro/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiProductIntroService.downloadImportTemplate(response);
    }

    /**
     * 导入产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "导入产品介绍表")
    @CommonLog("导入产品介绍表")
    @SaCheckPermission("/biz/apiproductintro/importData")
    @PostMapping("/biz/apiproductintro/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiProductIntroService.importData(file));
    }

    /**
     * 导出产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    @Operation(summary = "导出产品介绍表")
    @SaCheckPermission("/biz/apiproductintro/exportData")
    @PostMapping(value = "/biz/apiproductintro/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiProductIntroIdParam> apiProductIntroIdParamList, HttpServletResponse response) throws IOException {
        apiProductIntroService.exportData(apiProductIntroIdParamList, response);
    }
}
