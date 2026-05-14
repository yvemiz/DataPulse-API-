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
package vip.xiaonuo.biz.modular.apipublishcontent.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apipublishcontent.entity.ApiPublishContent;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentAddParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentEditParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentIdParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentPageParam;
import java.io.IOException;
import java.util.List;

/**
 * 发布内容表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:22
 **/
public interface ApiPublishContentService extends IService<ApiPublishContent> {

    /**
     * 获取发布内容表分页
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    Page<ApiPublishContent> page(ApiPublishContentPageParam apiPublishContentPageParam);

    /**
     * 添加发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    void add(ApiPublishContentAddParam apiPublishContentAddParam);

    /**
     * 编辑发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    void edit(ApiPublishContentEditParam apiPublishContentEditParam);

    /**
     * 删除发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    void delete(List<ApiPublishContentIdParam> apiPublishContentIdParamList);

    /**
     * 获取发布内容表详情
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    ApiPublishContent detail(ApiPublishContentIdParam apiPublishContentIdParam);

    /**
     * 获取发布内容表详情
     *
     * @author yy
     * @date  2025/12/02 10:22
     **/
    ApiPublishContent queryEntity(String publishId);

    /**
     * 下载发布内容表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出发布内容表
     *
     * @author yy
     * @date  2025/12/02 10:22
     */
    void exportData(List<ApiPublishContentIdParam> apiPublishContentIdParamList, HttpServletResponse response) throws IOException;
}
