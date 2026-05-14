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
package vip.xiaonuo.biz.modular.apiuserbehavior.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apiuserbehavior.entity.ApiUserBehavior;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorAddParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorEditParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorIdParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorPageParam;
import java.io.IOException;
import java.util.List;

/**
 * 用户行为表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:11
 **/
public interface ApiUserBehaviorService extends IService<ApiUserBehavior> {

    /**
     * 获取用户行为表分页
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    Page<ApiUserBehavior> page(ApiUserBehaviorPageParam apiUserBehaviorPageParam);

    /**
     * 添加用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    void add(ApiUserBehaviorAddParam apiUserBehaviorAddParam);

    /**
     * 编辑用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    void edit(ApiUserBehaviorEditParam apiUserBehaviorEditParam);

    /**
     * 删除用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    void delete(List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList);

    /**
     * 获取用户行为表详情
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    ApiUserBehavior detail(ApiUserBehaviorIdParam apiUserBehaviorIdParam);

    /**
     * 获取用户行为表详情
     *
     * @author yy
     * @date  2025/12/02 10:11
     **/
    ApiUserBehavior queryEntity(String behaviorId);

    /**
     * 下载用户行为表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出用户行为表
     *
     * @author yy
     * @date  2025/12/02 10:11
     */
    void exportData(List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList, HttpServletResponse response) throws IOException;
}
