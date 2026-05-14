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
package vip.xiaonuo.biz.modular.apicomment.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apicomment.entity.ApiComment;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentAddParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentEditParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentIdParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentPageParam;
import java.io.IOException;
import java.util.List;

/**
 * API评论表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:14
 **/
public interface ApiCommentService extends IService<ApiComment> {

    /**
     * 获取API评论表分页
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    Page<ApiComment> page(ApiCommentPageParam apiCommentPageParam);

    /**
     * 添加API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    void add(ApiCommentAddParam apiCommentAddParam);

    /**
     * 编辑API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    void edit(ApiCommentEditParam apiCommentEditParam);

    /**
     * 删除API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    void delete(List<ApiCommentIdParam> apiCommentIdParamList);

    /**
     * 获取API评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    ApiComment detail(ApiCommentIdParam apiCommentIdParam);

    /**
     * 获取API评论表详情
     *
     * @author yy
     * @date  2025/12/02 10:14
     **/
    ApiComment queryEntity(String commentId);

    /**
     * 下载API评论表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出API评论表
     *
     * @author yy
     * @date  2025/12/02 10:14
     */
    void exportData(List<ApiCommentIdParam> apiCommentIdParamList, HttpServletResponse response) throws IOException;
}
