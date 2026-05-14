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
package vip.xiaonuo.biz.modular.apiuserbehavior.controller;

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
import vip.xiaonuo.biz.modular.apiuserbehavior.entity.ApiUserBehavior;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorAddParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorEditParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorIdParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorPageParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.service.ApiUserBehaviorService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 用户行为表控制器
 *
 * @author yy
 * @date  2025/12/02 10:11
 */
@Tag(name = "用户行为表控制器")
@RestController
@Validated
public class ApiUserBehaviorController {

    @Resource
    private ApiUserBehaviorService apiUserBehaviorService;

    /**
     * 获取用户行为表分页
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "获取用户行为表分页")
    @SaCheckPermission("/biz/apiuserbehavior/page")
    @GetMapping("/biz/apiuserbehavior/page")
    public CommonResult<Page<ApiUserBehavior>> page(ApiUserBehaviorPageParam apiUserBehaviorPageParam) {
        return CommonResult.data(apiUserBehaviorService.page(apiUserBehaviorPageParam));
    }

    /**
     * 添加用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "添加用户行为表")
    @CommonLog("添加用户行为表")
    @SaCheckPermission("/biz/apiuserbehavior/add")
    @PostMapping("/biz/apiuserbehavior/add")
    public CommonResult<String> add(@RequestBody @Valid ApiUserBehaviorAddParam apiUserBehaviorAddParam) {
        apiUserBehaviorService.add(apiUserBehaviorAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "编辑用户行为表")
    @CommonLog("编辑用户行为表")
    @SaCheckPermission("/biz/apiuserbehavior/edit")
    @PostMapping("/biz/apiuserbehavior/edit")
    public CommonResult<String> edit(@RequestBody @Valid ApiUserBehaviorEditParam apiUserBehaviorEditParam) {
        apiUserBehaviorService.edit(apiUserBehaviorEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "删除用户行为表")
    @CommonLog("删除用户行为表")
    @SaCheckPermission("/biz/apiuserbehavior/delete")
    @PostMapping("/biz/apiuserbehavior/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList) {
        apiUserBehaviorService.delete(apiUserBehaviorIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取用户行为表详情
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "获取用户行为表详情")
    @SaCheckPermission("/biz/apiuserbehavior/detail")
    @GetMapping("/biz/apiuserbehavior/detail")
    public CommonResult<ApiUserBehavior> detail(@Valid ApiUserBehaviorIdParam apiUserBehaviorIdParam) {
        return CommonResult.data(apiUserBehaviorService.detail(apiUserBehaviorIdParam));
    }

    /**
     * 下载用户行为表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "下载用户行为表导入模板")
    @GetMapping(value = "/biz/apiuserbehavior/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        apiUserBehaviorService.downloadImportTemplate(response);
    }

    /**
     * 导入用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "导入用户行为表")
    @CommonLog("导入用户行为表")
    @SaCheckPermission("/biz/apiuserbehavior/importData")
    @PostMapping("/biz/apiuserbehavior/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(apiUserBehaviorService.importData(file));
    }

    /**
     * 导出用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    @Operation(summary = "导出用户行为表")
    @SaCheckPermission("/biz/apiuserbehavior/exportData")
    @PostMapping(value = "/biz/apiuserbehavior/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList, HttpServletResponse response) throws IOException {
        apiUserBehaviorService.exportData(apiUserBehaviorIdParamList, response);
    }
}
