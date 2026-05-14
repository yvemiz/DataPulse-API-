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
package vip.xiaonuo.biz.modular.apiusersubscribe.controller;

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
import vip.xiaonuo.biz.modular.apiusersubscribe.entity.ApiUserSubscribe;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeAddParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeEditParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeIdParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribePageParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.service.ApiUserSubscribeService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 用户订阅表控制器
 *
 * @author yy
 * @date  2025/12/02 10:07
 */
@Tag(name = "用户订阅表控制器")
@RestController
@Validated
public class ApiUserSubscribeController {

    @Resource
    private ApiUserSubscribeService apiUserSubscribeService;

    /**
     * 获取用户订阅表分页
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "获取用户订阅表分页")
    @SaCheckPermission("/biz/apiusersubscribe/page")
    @GetMapping("/biz/apiusersubscribe/page")
    public CommonResult<Page<ApiUserSubscribe>> page(ApiUserSubscribePageParam apiUserSubscribePageParam) {
        return CommonResult.data(apiUserSubscribeService.page(apiUserSubscribePageParam));
    }

    /**
     * 添加用户订阅表
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "添加用户订阅表")
    @CommonLog("添加用户订阅表")
    @SaCheckPermission("/biz/apiusersubscribe/add")
    @PostMapping("/biz/apiusersubscribe/add")
    public CommonResult<String> add(@RequestBody @Valid ApiUserSubscribeAddParam apiUserSubscribeAddParam) {
        apiUserSubscribeService.add(apiUserSubscribeAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑用户订阅表
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "编辑用户订阅表")
    @CommonLog("编辑用户订阅表")
    @SaCheckPermission("/biz/apiusersubscribe/edit")
    @PostMapping("/biz/apiusersubscribe/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiUserSubscribeEditParam apiUserSubscribeEditParam) {
        apiUserSubscribeService.edit(apiUserSubscribeEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除用户订阅表
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "删除用户订阅表")
    @CommonLog("删除用户订阅表")
    @SaCheckPermission("/biz/apiusersubscribe/delete")
    @PostMapping("/biz/apiusersubscribe/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiUserSubscribeIdParam> apiUserSubscribeIdParamList) {
        apiUserSubscribeService.delete(apiUserSubscribeIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取用户订阅表详情
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "获取用户订阅表详情")
    @SaCheckPermission("/biz/apiusersubscribe/detail")
    @GetMapping("/biz/apiusersubscribe/detail")
    public CommonResult<ApiUserSubscribe> detail(@Valid ApiUserSubscribeIdParam apiUserSubscribeIdParam) {
        return CommonResult.data(apiUserSubscribeService.detail(apiUserSubscribeIdParam));
    }

    /**
     * 下载用户订阅表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "下载用户订阅表导入模板")
    @GetMapping(value = "/biz/apiusersubscribe/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiUserSubscribeService.downloadImportTemplate(response);
    }

    /**
     * 导入用户订阅表
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "导入用户订阅表")
    @CommonLog("导入用户订阅表")
    @SaCheckPermission("/biz/apiusersubscribe/importData")
    @PostMapping("/biz/apiusersubscribe/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiUserSubscribeService.importData(file));
    }

    /**
     * 导出用户订阅表
     *
     * @author yy
     * @date  2025/12/02 10:07
     */
    @Operation(summary = "导出用户订阅表")
    @SaCheckPermission("/biz/apiusersubscribe/exportData")
    @PostMapping(value = "/biz/apiusersubscribe/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiUserSubscribeIdParam> apiUserSubscribeIdParamList, HttpServletResponse response) throws IOException {
        apiUserSubscribeService.exportData(apiUserSubscribeIdParamList, response);
    }
}
