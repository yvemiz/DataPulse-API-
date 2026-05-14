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
package vip.xiaonuo.biz.modular.apiforumcomment.controller;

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
import vip.xiaonuo.biz.modular.apiforumcomment.entity.ApiForumComment;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentAddParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentEditParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentIdParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentPageParam;
import vip.xiaonuo.biz.modular.apiforumcomment.service.ApiForumCommentService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 论坛评论表控制器
 *
 * @author yy
 * @date  2025/12/02 10:20
 */
@Tag(name = "论坛评论表控制器")
@RestController
@Validated
public class ApiForumCommentController {

    @Resource
    private ApiForumCommentService apiForumCommentService;

    /**
     * 获取论坛评论表分页
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "获取论坛评论表分页")
    @SaCheckPermission("/biz/apiforumcomment/page")
    @GetMapping("/biz/apiforumcomment/page")
    public CommonResult<Page<ApiForumComment>> page(ApiForumCommentPageParam apiForumCommentPageParam) {
        return CommonResult.data(apiForumCommentService.page(apiForumCommentPageParam));
    }

    /**
     * 添加论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "添加论坛评论表")
    @CommonLog("添加论坛评论表")
    @SaCheckPermission("/biz/apiforumcomment/add")
    @PostMapping("/biz/apiforumcomment/add")
    public CommonResult<String> add(@RequestBody @Valid ApiForumCommentAddParam apiForumCommentAddParam) {
        apiForumCommentService.add(apiForumCommentAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "编辑论坛评论表")
    @CommonLog("编辑论坛评论表")
    @SaCheckPermission("/biz/apiforumcomment/edit")
    @PostMapping("/biz/apiforumcomment/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiForumCommentEditParam apiForumCommentEditParam) {
        apiForumCommentService.edit(apiForumCommentEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "删除论坛评论表")
    @CommonLog("删除论坛评论表")
    @SaCheckPermission("/biz/apiforumcomment/delete")
    @PostMapping("/biz/apiforumcomment/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiForumCommentIdParam> apiForumCommentIdParamList) {
        apiForumCommentService.delete(apiForumCommentIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取论坛评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "获取论坛评论表详情")
    @SaCheckPermission("/biz/apiforumcomment/detail")
    @GetMapping("/biz/apiforumcomment/detail")
    public CommonResult<ApiForumComment> detail(@Valid ApiForumCommentIdParam apiForumCommentIdParam) {
        return CommonResult.data(apiForumCommentService.detail(apiForumCommentIdParam));
    }

    /**
     * 下载论坛评论表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "下载论坛评论表导入模板")
    @GetMapping(value = "/biz/apiforumcomment/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiForumCommentService.downloadImportTemplate(response);
    }

    /**
     * 导入论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "导入论坛评论表")
    @CommonLog("导入论坛评论表")
    @SaCheckPermission("/biz/apiforumcomment/importData")
    @PostMapping("/biz/apiforumcomment/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiForumCommentService.importData(file));
    }

    /**
     * 导出论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    @Operation(summary = "导出论坛评论表")
    @SaCheckPermission("/biz/apiforumcomment/exportData")
    @PostMapping(value = "/biz/apiforumcomment/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiForumCommentIdParam> apiForumCommentIdParamList, HttpServletResponse response) throws IOException {
        apiForumCommentService.exportData(apiForumCommentIdParamList, response);
    }
}
