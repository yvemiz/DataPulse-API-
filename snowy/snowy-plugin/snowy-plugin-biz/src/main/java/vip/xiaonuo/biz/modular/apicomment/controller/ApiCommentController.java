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
package vip.xiaonuo.biz.modular.apicomment.controller;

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
import vip.xiaonuo.biz.modular.apicomment.entity.ApiComment;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentAddParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentEditParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentIdParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentPageParam;
import vip.xiaonuo.biz.modular.apicomment.service.ApiCommentService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * API评论表控制器
 *
 * @author yy
 * @date  2025/12/02 10:14
 */
@Tag(name = "API评论表控制器")
@RestController
@Validated
public class ApiCommentController {

    @Resource
    private ApiCommentService apiCommentService;

    /**
     * 获取API评论表分页
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "获取API评论表分页")
    @SaCheckPermission("/biz/apicomment/page")
    @GetMapping("/biz/apicomment/page")
    public CommonResult<Page<ApiComment>> page(ApiCommentPageParam apiCommentPageParam) {
        return CommonResult.data(apiCommentService.page(apiCommentPageParam));
    }

    /**
     * 添加API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "添加API评论表")
    @CommonLog("添加API评论表")
    @SaCheckPermission("/biz/apicomment/add")
    @PostMapping("/biz/apicomment/add")
    public CommonResult<String> add(@RequestBody @Valid ApiCommentAddParam apiCommentAddParam) {
        apiCommentService.add(apiCommentAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "编辑API评论表")
    @CommonLog("编辑API评论表")
    @SaCheckPermission("/biz/apicomment/edit")
    @PostMapping("/biz/apicomment/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiCommentEditParam apiCommentEditParam) {
        apiCommentService.edit(apiCommentEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "删除API评论表")
    @CommonLog("删除API评论表")
    @SaCheckPermission("/biz/apicomment/delete")
    @PostMapping("/biz/apicomment/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiCommentIdParam> apiCommentIdParamList) {
        apiCommentService.delete(apiCommentIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取API评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "获取API评论表详情")
    @SaCheckPermission("/biz/apicomment/detail")
    @GetMapping("/biz/apicomment/detail")
    public CommonResult<ApiComment> detail(@Valid ApiCommentIdParam apiCommentIdParam) {
        return CommonResult.data(apiCommentService.detail(apiCommentIdParam));
    }

    /**
     * 下载API评论表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "下载API评论表导入模板")
    @GetMapping(value = "/biz/apicomment/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiCommentService.downloadImportTemplate(response);
    }

    /**
     * 导入API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "导入API评论表")
    @CommonLog("导入API评论表")
    @SaCheckPermission("/biz/apicomment/importData")
    @PostMapping("/biz/apicomment/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiCommentService.importData(file));
    }

    /**
     * 导出API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    @Operation(summary = "导出API评论表")
    @SaCheckPermission("/biz/apicomment/exportData")
    @PostMapping(value = "/biz/apicomment/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiCommentIdParam> apiCommentIdParamList, HttpServletResponse response) throws IOException {
        apiCommentService.exportData(apiCommentIdParamList, response);
    }
}
