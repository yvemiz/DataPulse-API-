package vip.xiaonuo.client.modular.categoryclient.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.categoryclient.entity.CategoryClient;
import vip.xiaonuo.client.modular.categoryclient.mapper.CategoryClientMapper;
import vip.xiaonuo.client.modular.categoryclient.result.CategoryClientResult;
import vip.xiaonuo.client.modular.categoryclient.service.CategoryClientService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * API分类Service接口实现类
 *
 * @author yvemiz
 * @date 2025/12/03
 **/
@Service
public class CategoryClientServiceImpl extends ServiceImpl<CategoryClientMapper, CategoryClient> implements CategoryClientService {

    @Override
    public List<CategoryClientResult> getCategoryList() {
        // 查询所有启用的分类，按排序权重升序 eq(CategoryClient::getStatus, 1)
        LambdaQueryWrapper<CategoryClient> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper 
                   .orderByAsc(CategoryClient::getSort) // 按排序权重升序
                   .orderByAsc(CategoryClient::getCategoryId); // 如果排序权重相同，按ID排序
        
        List<CategoryClient> categoryList = super.list(queryWrapper);
        
        // 转换为返回格式
        if (CollectionUtil.isEmpty(categoryList)) {
            return CollectionUtil.newArrayList();
        }
        
        return categoryList.stream().map(category -> {
            CategoryClientResult result = new CategoryClientResult();
            result.setCategoryId(category.getCategoryId());
            result.setLabel(category.getCategoryName());
            return result;
        }).collect(Collectors.toList());
    }
}