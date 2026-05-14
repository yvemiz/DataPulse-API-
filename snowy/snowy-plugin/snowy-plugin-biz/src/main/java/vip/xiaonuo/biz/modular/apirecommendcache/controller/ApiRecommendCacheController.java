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
package vip.xiaonuo.biz.modular.apirecommendcache.controller;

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
import vip.xiaonuo.biz.modular.apirecommendcache.entity.ApiRecommendCache;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheAddParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheEditParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheIdParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCachePageParam;
import vip.xiaonuo.biz.modular.apirecommendcache.service.ApiRecommendCacheService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 推荐结果缓存表控制器
 *
 * @author yy
 * @date  2025/12/05 09:18
 */
@Tag(name = "推荐结果缓存表控制器")
@RestController
@Validated
public class ApiRecommendCacheController {

    @Resource
    private ApiRecommendCacheService apiRecommendCacheService;

    /**
     * 获取推荐结果缓存表分页
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "获取推荐结果缓存表分页")
    @SaCheckPermission("/biz/apirecommendcache/page")
    @GetMapping("/biz/apirecommendcache/page")
    public CommonResult<Page<ApiRecommendCache>> page(ApiRecommendCachePageParam apiRecommendCachePageParam) {
        return CommonResult.data(apiRecommendCacheService.page(apiRecommendCachePageParam));
    }

    /**
     * 添加推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "添加推荐结果缓存表")
    @CommonLog("添加推荐结果缓存表")
    @SaCheckPermission("/biz/apirecommendcache/add")
    @PostMapping("/biz/apirecommendcache/add")
    public CommonResult<String> add(@RequestBody @Valid ApiRecommendCacheAddParam apiRecommendCacheAddParam) {
        apiRecommendCacheService.add(apiRecommendCacheAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "编辑推荐结果缓存表")
    @CommonLog("编辑推荐结果缓存表")
    @SaCheckPermission("/biz/apirecommendcache/edit")
    @PostMapping("/biz/apirecommendcache/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiRecommendCacheEditParam apiRecommendCacheEditParam) {
        apiRecommendCacheService.edit(apiRecommendCacheEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "删除推荐结果缓存表")
    @CommonLog("删除推荐结果缓存表")
    @SaCheckPermission("/biz/apirecommendcache/delete")
    @PostMapping("/biz/apirecommendcache/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList) {
        apiRecommendCacheService.delete(apiRecommendCacheIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取推荐结果缓存表详情
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "获取推荐结果缓存表详情")
    @SaCheckPermission("/biz/apirecommendcache/detail")
    @GetMapping("/biz/apirecommendcache/detail")
    public CommonResult<ApiRecommendCache> detail(@Valid ApiRecommendCacheIdParam apiRecommendCacheIdParam) {
        return CommonResult.data(apiRecommendCacheService.detail(apiRecommendCacheIdParam));
    }

    /**
     * 下载推荐结果缓存表导入模板
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "下载推荐结果缓存表导入模板")
    @GetMapping(value = "/biz/apirecommendcache/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiRecommendCacheService.downloadImportTemplate(response);
    }

    /**
     * 导入推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "导入推荐结果缓存表")
    @CommonLog("导入推荐结果缓存表")
    @SaCheckPermission("/biz/apirecommendcache/importData")
    @PostMapping("/biz/apirecommendcache/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiRecommendCacheService.importData(file));
    }

    /**
     * 导出推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    @Operation(summary = "导出推荐结果缓存表")
    @SaCheckPermission("/biz/apirecommendcache/exportData")
    @PostMapping(value = "/biz/apirecommendcache/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList, HttpServletResponse response) throws IOException {
        apiRecommendCacheService.exportData(apiRecommendCacheIdParamList, response);
    }
}
