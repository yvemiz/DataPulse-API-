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
package vip.xiaonuo.biz.modular.apicategory.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apicategory.entity.ApiCategory;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryAddParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryEditParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryIdParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryPageParam;
import java.io.IOException;
import java.util.List;

/**
 * API分类表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:01
 **/
public interface ApiCategoryService extends IService<ApiCategory> {

    /**
     * 获取API分类表分页
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    Page<ApiCategory> page(ApiCategoryPageParam apiCategoryPageParam);

    /**
     * 添加API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    void add(ApiCategoryAddParam apiCategoryAddParam);

    /**
     * 编辑API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    void edit(ApiCategoryEditParam apiCategoryEditParam);

    /**
     * 删除API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    void delete(List<ApiCategoryIdParam> apiCategoryIdParamList);

    /**
     * 获取API分类表详情
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    ApiCategory detail(ApiCategoryIdParam apiCategoryIdParam);

    /**
     * 获取API分类表详情
     *
     * @author yy
     * @date  2025/12/02 10:01
     **/
    ApiCategory queryEntity(String categoryId);

    /**
     * 下载API分类表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出API分类表
     *
     * @author yy
     * @date  2025/12/02 10:01
     */
    void exportData(List<ApiCategoryIdParam> apiCategoryIdParamList, HttpServletResponse response) throws IOException;
}
