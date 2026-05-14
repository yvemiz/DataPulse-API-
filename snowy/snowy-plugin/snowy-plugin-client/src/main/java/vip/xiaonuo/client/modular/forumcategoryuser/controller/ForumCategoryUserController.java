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
package vip.xiaonuo.client.modular.forumcategoryuser.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.xiaonuo.common.pojo.CommonResult;
import vip.xiaonuo.client.modular.forumcategoryuser.result.ForumCategoryUserResult;
import vip.xiaonuo.client.modular.forumcategoryuser.service.ForumCategoryUserService;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 论坛分类控制器
 *
 * @author TraeAI
 * @date 2026/02/04
 */
@Tag(name = "论坛分类控制器")
@RestController
@Validated
public class ForumCategoryUserController {

    @Resource
    private ForumCategoryUserService forumCategoryUserService;

    /**
     * 获取论坛分类列表
     *
     * @author TraeAI
     * @date 2026/02/04
     */
    @Operation(summary = "获取论坛分类列表")
    @GetMapping("/client/forumcategoryuser/list")
    public CommonResult<List<ForumCategoryUserResult>> list() {
        return CommonResult.data(forumCategoryUserService.getCategoryList());
    }
}
