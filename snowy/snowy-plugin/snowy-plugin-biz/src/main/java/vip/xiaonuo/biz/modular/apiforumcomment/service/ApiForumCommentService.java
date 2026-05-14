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
package vip.xiaonuo.biz.modular.apiforumcomment.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apiforumcomment.entity.ApiForumComment;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentAddParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentEditParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentIdParam;
import vip.xiaonuo.biz.modular.apiforumcomment.param.ApiForumCommentPageParam;
import java.io.IOException;
import java.util.List;

/**
 * 论坛评论表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:20
 **/
public interface ApiForumCommentService extends IService<ApiForumComment> {

    /**
     * 获取论坛评论表分页
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    Page<ApiForumComment> page(ApiForumCommentPageParam apiForumCommentPageParam);

    /**
     * 添加论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    void add(ApiForumCommentAddParam apiForumCommentAddParam);

    /**
     * 编辑论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    void edit(ApiForumCommentEditParam apiForumCommentEditParam);

    /**
     * 删除论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    void delete(List<ApiForumCommentIdParam> apiForumCommentIdParamList);

    /**
     * 获取论坛评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    ApiForumComment detail(ApiForumCommentIdParam apiForumCommentIdParam);

    /**
     * 获取论坛评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:20
     **/
    ApiForumComment queryEntity(String commentId);

    /**
     * 下载论坛评论表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出论坛评论表
     *
     * @author yy
     * @date  2025/12/02 10:20
     */
    void exportData(List<ApiForumCommentIdParam> apiForumCommentIdParamList, HttpServletResponse response) throws IOException;
}
