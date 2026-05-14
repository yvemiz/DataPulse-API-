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
package vip.xiaonuo.biz.modular.ClientUserOption.controller;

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
import vip.xiaonuo.biz.modular.ClientUserOption.entity.ClientUserOption;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionAddParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionEditParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionIdParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionPageParam;
import vip.xiaonuo.biz.modular.ClientUserOption.service.ClientUserOptionService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * C端用户控制器
 *
 * @author yy
 * @date  2025/12/02 16:05
 */
@Tag(name = "C端用户控制器")
@RestController
@Validated
public class ClientUserOptionController {

    @Resource
    private ClientUserOptionService clientUserOptionService;

    /**
     * 获取C端用户分页
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "获取C端用户分页")
    @SaCheckPermission("/biz/ClientUserOption/page")
    @GetMapping("/biz/ClientUserOption/page")
    public CommonResult<Page<ClientUserOption>> page(ClientUserOptionPageParam clientUserOptionPageParam) {
        return CommonResult.data(clientUserOptionService.page(clientUserOptionPageParam));
    }

    /**
     * 添加C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "添加C端用户")
    @CommonLog("添加C端用户")
    @SaCheckPermission("/biz/ClientUserOption/add")
    @PostMapping("/biz/ClientUserOption/add")
    public CommonResult<String> add(@RequestBody @Valid ClientUserOptionAddParam clientUserOptionAddParam) {
        clientUserOptionService.add(clientUserOptionAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "编辑C端用户")
    @CommonLog("编辑C端用户")
    @SaCheckPermission("/biz/ClientUserOption/edit")
    @PostMapping("/biz/ClientUserOption/edit")
    public CommonResult<String> edit(@RequestBody @Valid ClientUserOptionEditParam clientUserOptionEditParam) {
        clientUserOptionService.edit(clientUserOptionEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "删除C端用户")
    @CommonLog("删除C端用户")
    @SaCheckPermission("/biz/ClientUserOption/delete")
    @PostMapping("/biz/ClientUserOption/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ClientUserOptionIdParam> clientUserOptionIdParamList) {
        clientUserOptionService.delete(clientUserOptionIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取C端用户详情
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "获取C端用户详情")
    @SaCheckPermission("/biz/ClientUserOption/detail")
    @GetMapping("/biz/ClientUserOption/detail")
    public CommonResult<ClientUserOption> detail(@Valid ClientUserOptionIdParam clientUserOptionIdParam) {
        return CommonResult.data(clientUserOptionService.detail(clientUserOptionIdParam));
    }

    /**
     * 下载C端用户导入模板
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "下载C端用户导入模板")
    @GetMapping(value = "/biz/ClientUserOption/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        clientUserOptionService.downloadImportTemplate(response);
    }

    /**
     * 导入C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "导入C端用户")
    @CommonLog("导入C端用户")
    @SaCheckPermission("/biz/ClientUserOption/importData")
    @PostMapping("/biz/ClientUserOption/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(clientUserOptionService.importData(file));
    }

    /**
     * 导出C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    @Operation(summary = "导出C端用户")
    @SaCheckPermission("/biz/ClientUserOption/exportData")
    @PostMapping(value = "/biz/ClientUserOption/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ClientUserOptionIdParam> clientUserOptionIdParamList, HttpServletResponse response) throws IOException {
        clientUserOptionService.exportData(clientUserOptionIdParamList, response);
    }
}
