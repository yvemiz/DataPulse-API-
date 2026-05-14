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
package vip.xiaonuo.biz.modular.ClientUserOption.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.biz.modular.ClientUserOption.entity.ClientUserOption;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionAddParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionEditParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionIdParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionPageParam;
import java.io.IOException;
import java.util.List;

/**
 * C端用户Service接口
 *
 * @author yy
 * @date  2025/12/02 16:05
 **/
public interface ClientUserOptionService extends IService<ClientUserOption> {

    /**
     * 获取C端用户分页
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    Page<ClientUserOption> page(ClientUserOptionPageParam clientUserOptionPageParam);

    /**
     * 添加C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    void add(ClientUserOptionAddParam clientUserOptionAddParam);

    /**
     * 编辑C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    void edit(ClientUserOptionEditParam clientUserOptionEditParam);

    /**
     * 删除C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    void delete(List<ClientUserOptionIdParam> clientUserOptionIdParamList);

    /**
     * 获取C端用户详情
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    ClientUserOption detail(ClientUserOptionIdParam clientUserOptionIdParam);

    /**
     * 获取C端用户详情
     *
     * @author yy
     * @date  2025/12/02 16:05
     **/
    ClientUserOption queryEntity(String id);

    /**
     * 下载C端用户导入模板
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出C端用户
     *
     * @author yy
     * @date  2025/12/02 16:05
     */
    void exportData(List<ClientUserOptionIdParam> clientUserOptionIdParamList, HttpServletResponse response) throws IOException;
}
