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
package vip.xiaonuo.client.modular.forumcategoryuser.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.xiaonuo.client.modular.forumcategoryuser.entity.ForumCategoryUser;
import vip.xiaonuo.client.modular.forumcategoryuser.mapper.ForumCategoryUserMapper;
import vip.xiaonuo.client.modular.forumcategoryuser.result.ForumCategoryUserResult;
import vip.xiaonuo.client.modular.forumcategoryuser.service.ForumCategoryUserService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 论坛分类Service接口实现类
 *
 * @author TraeAI
 * @date 2026/02/04
 **/
@Service
public class ForumCategoryUserServiceImpl extends ServiceImpl<ForumCategoryUserMapper, ForumCategoryUser> implements ForumCategoryUserService {

    @Override
    public List<ForumCategoryUserResult> getCategoryList() {
        // 查询所有启用的分类，按排序权重升序
        LambdaQueryWrapper<ForumCategoryUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ForumCategoryUser::getStatus, 1)
                   .orderByAsc(ForumCategoryUser::getSort);
        
        List<ForumCategoryUser> categoryList = super.list(queryWrapper);
        
        // 转换为返回格式
        if (CollectionUtil.isEmpty(categoryList)) {
            return CollectionUtil.newArrayList();
        }
        
        return categoryList.stream().map(category -> {
            ForumCategoryUserResult result = new ForumCategoryUserResult();
            result.setCategoryId(category.getCategoryId());
            result.setCategoryName(category.getCategoryName());
            result.setSort(category.getSort());
            return result;
        }).collect(Collectors.toList());
    }
}
