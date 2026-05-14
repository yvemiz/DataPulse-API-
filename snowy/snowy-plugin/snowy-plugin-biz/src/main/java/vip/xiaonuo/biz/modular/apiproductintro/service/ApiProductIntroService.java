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
package vip.xiaonuo.biz.modular.apiproductintro.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apiproductintro.entity.ApiProductIntro;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroAddParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroEditParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroIdParam;
import vip.xiaonuo.biz.modular.apiproductintro.param.ApiProductIntroPageParam;
import java.io.IOException;
import java.util.List;

/**
 * 产品介绍表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:25
 **/
public interface ApiProductIntroService extends IService<ApiProductIntro> {

    /**
     * 获取产品介绍表分页
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    Page<ApiProductIntro> page(ApiProductIntroPageParam apiProductIntroPageParam);

    /**
     * 添加产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    void add(ApiProductIntroAddParam apiProductIntroAddParam);

    /**
     * 编辑产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    void edit(ApiProductIntroEditParam apiProductIntroEditParam);

    /**
     * 删除产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    void delete(List<ApiProductIntroIdParam> apiProductIntroIdParamList);

    /**
     * 获取产品介绍表详情
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    ApiProductIntro detail(ApiProductIntroIdParam apiProductIntroIdParam);

    /**
     * 获取产品介绍表详情
     *
     * @author yy
     * @date  2025/12/02 10:25
     **/
    ApiProductIntro queryEntity(String introId);

    /**
     * 下载产品介绍表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出产品介绍表
     *
     * @author yy
     * @date  2025/12/02 10:25
     */
    void exportData(List<ApiProductIntroIdParam> apiProductIntroIdParamList, HttpServletResponse response) throws IOException;
}
