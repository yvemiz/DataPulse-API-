package vip.xiaonuo.client.modular.categoryclient.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.categoryclient.entity.CategoryClient;
import vip.xiaonuo.client.modular.categoryclient.result.CategoryClientResult;
import java.util.List;

/**
 * API分类Service接口
 *
 * @author yvemiz
 * @date 2025/12/03
 **/
public interface CategoryClientService extends IService<CategoryClient> {

    /**
     * 获取API分类列表
     *
     * @author yvemiz
     * @date 2025/12/03
     */
    List<CategoryClientResult> getCategoryList();
}