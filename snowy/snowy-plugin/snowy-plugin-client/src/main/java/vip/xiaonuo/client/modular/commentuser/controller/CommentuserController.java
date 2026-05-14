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
package vip.xiaonuo.client.modular.commentuser.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserAddParam;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserIdParam;
import vip.xiaonuo.client.modular.commentuser.result.CommentuserResult;
import vip.xiaonuo.client.modular.commentuser.service.CommentuserService;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import cn.dev33.satoken.annotation.SaCheckLogin;
import java.util.List;

/**
 * API评论控制器
 *
 * @author TraeAI
 * @date 2026/02/02
 */
@Tag(name = "API评论控制器")
@RestController
@Validated
public class CommentuserController {

    @Resource
    private CommentuserService commentuserService;

    /**
     * 获取API评论列表
     *
     * @author TraeAI
     * @date 2026/02/02
     */
    @Operation(summary = "获取API评论列表")
    @GetMapping("/client/commentuser/list")
    public CommonResult<List<CommentuserResult>> list(@RequestParam("apiId") String apiId) {
        return CommonResult.data(commentuserService.list(apiId));
    }

    /**
     * 发布API评论
     *
     * @author TraeAI
     * @date 2026/02/02
     */
    @Operation(summary = "发布API评论")
    @PostMapping("/client/commentuser/add")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<String> add(@RequestBody @Validated CommentuserAddParam commentuserAddParam) {
        commentuserService.add(commentuserAddParam);
        return CommonResult.ok();
    }

    /**
     * 点赞API评论
     *
     * @author TraeAI
     * @date 2026/04/08
     */
    @Operation(summary = "点赞API评论")
    @PostMapping("/client/commentuser/like")
    @SaCheckLogin(type = StpClientUtil.TYPE)
    public CommonResult<String> like(@RequestBody @Validated CommentuserIdParam commentuserIdParam) {
        commentuserService.like(commentuserIdParam);
        return CommonResult.ok();
    }
}
