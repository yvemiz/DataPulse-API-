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
package vip.xiaonuo.biz.modular.apicalllog.controller;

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
import vip.xiaonuo.biz.modular.apicalllog.entity.ApiCallLog;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogAddParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogEditParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogIdParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogPageParam;
import vip.xiaonuo.biz.modular.apicalllog.service.ApiCallLogService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * API调用记录表控制器
 *
 * @author yy
 * @date  2025/12/02 10:08
 */
@Tag(name = "API调用记录表控制器")
@RestController
@Validated
public class ApiCallLogController {

    @Resource
    private ApiCallLogService apiCallLogService;

    /**
     * 获取API调用记录表分页
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "获取API调用记录表分页")
    @SaCheckPermission("/biz/apicalllog/page")
    @GetMapping("/biz/apicalllog/page")
    public CommonResult<Page<ApiCallLog>> page(ApiCallLogPageParam apiCallLogPageParam) {
        return CommonResult.data(apiCallLogService.page(apiCallLogPageParam));
    }

    /**
     * 添加API调用记录表
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "添加API调用记录表")
    @CommonLog("添加API调用记录表")
    @SaCheckPermission("/biz/apicalllog/add")
    @PostMapping("/biz/apicalllog/add")
    public CommonResult<String> add(@RequestBody @Valid ApiCallLogAddParam apiCallLogAddParam) {
        apiCallLogService.add(apiCallLogAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑API调用记录表
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "编辑API调用记录表")
    @CommonLog("编辑API调用记录表")
    @SaCheckPermission("/biz/apicalllog/edit")
    @PostMapping("/biz/apicalllog/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiCallLogEditParam apiCallLogEditParam) {
        apiCallLogService.edit(apiCallLogEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除API调用记录表
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "删除API调用记录表")
    @CommonLog("删除API调用记录表")
    @SaCheckPermission("/biz/apicalllog/delete")
    @PostMapping("/biz/apicalllog/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiCallLogIdParam> apiCallLogIdParamList) {
        apiCallLogService.delete(apiCallLogIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取API调用记录表详情
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "获取API调用记录表详情")
    @SaCheckPermission("/biz/apicalllog/detail")
    @GetMapping("/biz/apicalllog/detail")
    public CommonResult<ApiCallLog> detail(@Valid ApiCallLogIdParam apiCallLogIdParam) {
        return CommonResult.data(apiCallLogService.detail(apiCallLogIdParam));
    }

    /**
     * 下载API调用记录表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "下载API调用记录表导入模板")
    @GetMapping(value = "/biz/apicalllog/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiCallLogService.downloadImportTemplate(response);
    }

    /**
     * 导入API调用记录表
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "导入API调用记录表")
    @CommonLog("导入API调用记录表")
    @SaCheckPermission("/biz/apicalllog/importData")
    @PostMapping("/biz/apicalllog/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiCallLogService.importData(file));
    }

    /**
     * 导出API调用记录表
     *
     * @author yy
     * @date  2025/12/02 10:08
     */
    @Operation(summary = "导出API调用记录表")
    @SaCheckPermission("/biz/apicalllog/exportData")
    @PostMapping(value = "/biz/apicalllog/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiCallLogIdParam> apiCallLogIdParamList, HttpServletResponse response) throws IOException {
        apiCallLogService.exportData(apiCallLogIdParamList, response);
    }
}
