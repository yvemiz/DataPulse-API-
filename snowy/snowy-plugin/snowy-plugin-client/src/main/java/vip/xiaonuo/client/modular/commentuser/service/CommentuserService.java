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
package vip.xiaonuo.client.modular.commentuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.commentuser.entity.Commentuser;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserAddParam;
import vip.xiaonuo.client.modular.commentuser.param.CommentuserIdParam;
import vip.xiaonuo.client.modular.commentuser.result.CommentuserResult;

import java.util.List;

/**
 * API评论Service接口
 *
 * @author TraeAI
 * @date 2026/02/02
 **/
public interface CommentuserService extends IService<Commentuser> {

    /**
     * 获取API评论列表
     *
     * @param apiId API ID
     * @return 评论列表结果
     * @author TraeAI
     * @date 2026/02/02
     */
    List<CommentuserResult> list(String apiId);

    /**
     * 发布评论
     *
     * @param commentuserAddParam 添加参数
     * @author TraeAI
     * @date 2026/02/02
     */
    void add(CommentuserAddParam commentuserAddParam);

    /**
     * 点赞评论
     *
     * @param commentuserIdParam 点赞参数
     * @author TraeAI
     * @date 2026/04/08
     */
    void like(CommentuserIdParam commentuserIdParam);
}
