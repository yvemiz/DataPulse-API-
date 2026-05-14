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
package vip.xiaonuo.biz.modular.apimessage.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.apimessage.entity.ApiMessage;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageAddParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageEditParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageIdParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessagePageParam;
import java.io.IOException;
import java.util.List;

/**
 * 消息表Service接口
 *
 * @author yy
 * @date  2025/12/02 10:24
 **/
public interface ApiMessageService extends IService<ApiMessage> {

    /**
     * 获取消息表分页
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    Page<ApiMessage> page(ApiMessagePageParam apiMessagePageParam);

    /**
     * 添加消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    void add(ApiMessageAddParam apiMessageAddParam);

    /**
     * 编辑消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    void edit(ApiMessageEditParam apiMessageEditParam);

    /**
     * 删除消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    void delete(List<ApiMessageIdParam> apiMessageIdParamList);

    /**
     * 获取消息表详情
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    ApiMessage detail(ApiMessageIdParam apiMessageIdParam);

    /**
     * 获取消息表详情
     *
     * @author yy
     * @date  2025/12/02 10:24
     **/
    ApiMessage queryEntity(String messageId);

    /**
     * 下载消息表导入模板
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出消息表
     *
     * @author yy
     * @date  2025/12/02 10:24
     */
    void exportData(List<ApiMessageIdParam> apiMessageIdParamList, HttpServletResponse response) throws IOException;
}
