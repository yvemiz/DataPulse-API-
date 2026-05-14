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
package vip.xiaonuo.biz.modular.apimetadata.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apimetadata.entity.ApiMetadata;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataAddParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataEditParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataIdParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataPageParam;
import java.io.IOException;
import java.util.List;

/**
 * API元数据表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:05
 **/
public interface ApiMetadataService extends IService<ApiMetadata> {

    /**
     * 获取API元数据表分页
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    Page<ApiMetadata> page(ApiMetadataPageParam apiMetadataPageParam);

    /**
     * 添加API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    void add(ApiMetadataAddParam apiMetadataAddParam);

    /**
     * 编辑API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    void edit(ApiMetadataEditParam apiMetadataEditParam);

    /**
     * 删除API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    void delete(List<ApiMetadataIdParam> apiMetadataIdParamList);

    /**
     * 获取API元数据表详情
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    ApiMetadata detail(ApiMetadataIdParam apiMetadataIdParam);

    /**
     * 获取API元数据表详情
     *
     * @author yy
     * @date  2025/12/02 10:05
     **/
    ApiMetadata queryEntity(String apiId);

    /**
     * 下载API元数据表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出API元数据表
     *
     * @author yy
     * @date  2025/12/02 10:05
     */
    void exportData(List<ApiMetadataIdParam> apiMetadataIdParamList, HttpServletResponse response) throws IOException;
}
