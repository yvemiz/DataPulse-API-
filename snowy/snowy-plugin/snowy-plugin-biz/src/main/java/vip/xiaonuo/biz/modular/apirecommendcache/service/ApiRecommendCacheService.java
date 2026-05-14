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
package vip.xiaonuo.biz.modular.apirecommendcache.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apirecommendcache.entity.ApiRecommendCache;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheAddParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheEditParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheIdParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCachePageParam;
import java.io.IOException;
import java.util.List;

/**
 * 推荐结果缓存表Service接口
 *
 * @author yy
 * @date  2025/12/05 09:18
 **/
public interface ApiRecommendCacheService extends IService<ApiRecommendCache> {

    /**
     * 获取推荐结果缓存表分页
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    Page<ApiRecommendCache> page(ApiRecommendCachePageParam apiRecommendCachePageParam);

    /**
     * 添加推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    void add(ApiRecommendCacheAddParam apiRecommendCacheAddParam);

    /**
     * 编辑推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    void edit(ApiRecommendCacheEditParam apiRecommendCacheEditParam);

    /**
     * 删除推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    void delete(List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList);

    /**
     * 获取推荐结果缓存表详情
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    ApiRecommendCache detail(ApiRecommendCacheIdParam apiRecommendCacheIdParam);

    /**
     * 获取推荐结果缓存表详情
     *
     * @author yy
     * @date  2025/12/05 09:18
     **/
    ApiRecommendCache queryEntity(String cacheId);

    /**
     * 下载推荐结果缓存表导入模板
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出推荐结果缓存表
     *
     * @author yy
     * @date  2025/12/05 09:18
     */
    void exportData(List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList, HttpServletResponse response) throws IOException;
}
