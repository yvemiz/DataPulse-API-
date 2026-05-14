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
package vip.xiaonuo.biz.modular.apiforumpost.controller;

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
import vip.xiaonuo.biz.modular.apiforumpost.entity.ApiForumPost;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostAddParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostEditParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostIdParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostPageParam;
import vip.xiaonuo.biz.modular.apiforumpost.service.ApiForumPostService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 论坛帖子表控制器
 *
 * @author yy
 * @date  2025/12/02 10:17
 */
@Tag(name = "论坛帖子表控制器")
@RestController
@Validated
public class ApiForumPostController {

    @Resource
    private ApiForumPostService apiForumPostService;

    /**
     * 获取论坛帖子表分页
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "获取论坛帖子表分页")
    @SaCheckPermission("/biz/apiforumpost/page")
    @GetMapping("/biz/apiforumpost/page")
    public CommonResult<Page<ApiForumPost>> page(ApiForumPostPageParam apiForumPostPageParam) {
        return CommonResult.data(apiForumPostService.page(apiForumPostPageParam));
    }

    /**
     * 添加论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "添加论坛帖子表")
    @CommonLog("添加论坛帖子表")
    @SaCheckPermission("/biz/apiforumpost/add")
    @PostMapping("/biz/apiforumpost/add")
    public CommonResult<String> add(@RequestBody @Valid ApiForumPostAddParam apiForumPostAddParam) {
        apiForumPostService.add(apiForumPostAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "编辑论坛帖子表")
    @CommonLog("编辑论坛帖子表")
    @SaCheckPermission("/biz/apiforumpost/edit")
    @PostMapping("/biz/apiforumpost/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiForumPostEditParam apiForumPostEditParam) {
        apiForumPostService.edit(apiForumPostEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "删除论坛帖子表")
    @CommonLog("删除论坛帖子表")
    @SaCheckPermission("/biz/apiforumpost/delete")
    @PostMapping("/biz/apiforumpost/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiForumPostIdParam> apiForumPostIdParamList) {
        apiForumPostService.delete(apiForumPostIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取论坛帖子表详情
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "获取论坛帖子表详情")
    @SaCheckPermission("/biz/apiforumpost/detail")
    @GetMapping("/biz/apiforumpost/detail")
    public CommonResult<ApiForumPost> detail(@Valid ApiForumPostIdParam apiForumPostIdParam) {
        return CommonResult.data(apiForumPostService.detail(apiForumPostIdParam));
    }

    /**
     * 下载论坛帖子表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "下载论坛帖子表导入模板")
    @GetMapping(value = "/biz/apiforumpost/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiForumPostService.downloadImportTemplate(response);
    }

    /**
     * 导入论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "导入论坛帖子表")
    @CommonLog("导入论坛帖子表")
    @SaCheckPermission("/biz/apiforumpost/importData")
    @PostMapping("/biz/apiforumpost/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiForumPostService.importData(file));
    }

    /**
     * 导出论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    @Operation(summary = "导出论坛帖子表")
    @SaCheckPermission("/biz/apiforumpost/exportData")
    @PostMapping(value = "/biz/apiforumpost/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiForumPostIdParam> apiForumPostIdParamList, HttpServletResponse response) throws IOException {
        apiForumPostService.exportData(apiForumPostIdParamList, response);
    }
}
