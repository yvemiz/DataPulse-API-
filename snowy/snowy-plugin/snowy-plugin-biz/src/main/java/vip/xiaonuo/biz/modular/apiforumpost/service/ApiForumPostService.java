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
package vip.xiaonuo.biz.modular.apiforumpost.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apiforumpost.entity.ApiForumPost;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostAddParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostEditParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostIdParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostPageParam;
import java.io.IOException;
import java.util.List;

/**
 * 论坛帖子表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:17
 **/
public interface ApiForumPostService extends IService<ApiForumPost> {

    /**
     * 获取论坛帖子表分页
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    Page<ApiForumPost> page(ApiForumPostPageParam apiForumPostPageParam);

    /**
     * 添加论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    void add(ApiForumPostAddParam apiForumPostAddParam);

    /**
     * 编辑论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    void edit(ApiForumPostEditParam apiForumPostEditParam);

    /**
     * 删除论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    void delete(List<ApiForumPostIdParam> apiForumPostIdParamList);

    /**
     * 获取论坛帖子表详情
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    ApiForumPost detail(ApiForumPostIdParam apiForumPostIdParam);

    /**
     * 获取论坛帖子表详情
     *
     * @author yy
     * @date  2025/12/02 10:17
     **/
    ApiForumPost queryEntity(String postId);

    /**
     * 下载论坛帖子表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出论坛帖子表
     *
     * @author yy
     * @date  2025/12/02 10:17
     */
    void exportData(List<ApiForumPostIdParam> apiForumPostIdParamList, HttpServletResponse response) throws IOException;
}
