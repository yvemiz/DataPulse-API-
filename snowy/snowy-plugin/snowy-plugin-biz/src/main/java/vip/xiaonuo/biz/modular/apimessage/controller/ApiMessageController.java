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
package vip.xiaonuo.biz.modular.apimessage.controller;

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
import vip.xiaonuo.biz.modular.apimessage.entity.ApiMessage;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageAddParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageEditParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageIdParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessagePageParam;
import vip.xiaonuo.biz.modular.apimessage.service.ApiMessageService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 消息表控制器
 *
 * @author yy
 * @date  2025/12/02 10:24
 */
@Tag(name = "消息表控制器")
@RestController
@Validated
public class ApiMessageController {

    @Resource
    private ApiMessageService apiMessageService;

    /**
     * 获取消息表分页
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "获取消息表分页")
    @SaCheckPermission("/biz/apimessage/page")
    @GetMapping("/biz/apimessage/page")
    public CommonResult<Page<ApiMessage>> page(ApiMessagePageParam apiMessagePageParam) {
        return CommonResult.data(apiMessageService.page(apiMessagePageParam));
    }

    /**
     * 添加消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "添加消息表")
    @CommonLog("添加消息表")
    @SaCheckPermission("/biz/apimessage/add")
    @PostMapping("/biz/apimessage/add")
    public CommonResult<String> add(@RequestBody @Valid ApiMessageAddParam apiMessageAddParam) {
        apiMessageService.add(apiMessageAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "编辑消息表")
    @CommonLog("编辑消息表")
    @SaCheckPermission("/biz/apimessage/edit")
    @PostMapping("/biz/apimessage/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiMessageEditParam apiMessageEditParam) {
        apiMessageService.edit(apiMessageEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "删除消息表")
    @CommonLog("删除消息表")
    @SaCheckPermission("/biz/apimessage/delete")
    @PostMapping("/biz/apimessage/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiMessageIdParam> apiMessageIdParamList) {
        apiMessageService.delete(apiMessageIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取消息表详情
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "获取消息表详情")
    @SaCheckPermission("/biz/apimessage/detail")
    @GetMapping("/biz/apimessage/detail")
    public CommonResult<ApiMessage> detail(@Valid ApiMessageIdParam apiMessageIdParam) {
        return CommonResult.data(apiMessageService.detail(apiMessageIdParam));
    }

    /**
     * 下载消息表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "下载消息表导入模板")
    @GetMapping(value = "/biz/apimessage/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiMessageService.downloadImportTemplate(response);
    }

    /**
     * 导入消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "导入消息表")
    @CommonLog("导入消息表")
    @SaCheckPermission("/biz/apimessage/importData")
    @PostMapping("/biz/apimessage/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiMessageService.importData(file));
    }

    /**
     * 导出消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    @Operation(summary = "导出消息表")
    @SaCheckPermission("/biz/apimessage/exportData")
    @PostMapping(value = "/biz/apimessage/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiMessageIdParam> apiMessageIdParamList, HttpServletResponse response) throws IOException {
        apiMessageService.exportData(apiMessageIdParamList, response);
    }
}
