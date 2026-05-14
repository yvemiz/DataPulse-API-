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
package vip.xiaonuo.biz.modular.apiforumcategory.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.xiaonuo.common.enums.CommonSortOrderEnum;
import vip.xiaonuo.common.exception.CommonException;
import vip.xiaonuo.common.page.CommonPageRequest;
import java.math.BigDecimal;
import java.util.Date;
import vip.xiaonuo.biz.modular.apiforumcategory.entity.ApiForumCategory;
import vip.xiaonuo.biz.modular.apiforumcategory.mapper.ApiForumCategoryMapper;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryAddParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryEditParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryIdParam;
import vip.xiaonuo.biz.modular.apiforumcategory.param.ApiForumCategoryPageParam;
import vip.xiaonuo.biz.modular.apiforumcategory.service.ApiForumCategoryService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 论坛分类表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:15
 **/
@Service
public class ApiForumCategoryServiceImpl extends ServiceImpl<ApiForumCategoryMapper, ApiForumCategory> implements ApiForumCategoryService {

    @Override
    public Page<ApiForumCategory> page(ApiForumCategoryPageParam apiForumCategoryPageParam) {
        QueryWrapper<ApiForumCategory> queryWrapper = new QueryWrapper<ApiForumCategory>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiForumCategoryPageParam.getCategoryName())) {
            queryWrapper.lambda().like(ApiForumCategory::getCategoryName, apiForumCategoryPageParam.getCategoryName());
        }
        if(ObjectUtil.isNotEmpty(apiForumCategoryPageParam.getStatus())) {
            queryWrapper.lambda().eq(ApiForumCategory::getStatus, apiForumCategoryPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(apiForumCategoryPageParam.getSortField(), apiForumCategoryPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiForumCategoryPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiForumCategoryPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiForumCategoryPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiForumCategory::getCategoryId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiForumCategoryAddParam apiForumCategoryAddParam) {
        ApiForumCategory apiForumCategory = BeanUtil.toBean(apiForumCategoryAddParam, ApiForumCategory.class);
        this.save(apiForumCategory);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiForumCategoryEditParam apiForumCategoryEditParam) {
        ApiForumCategory apiForumCategory = this.queryEntity(apiForumCategoryEditParam.getCategoryId());
        BeanUtil.copyProperties(apiForumCategoryEditParam, apiForumCategory);
        this.updateById(apiForumCategory);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiForumCategoryIdParam> apiForumCategoryIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiForumCategoryIdParamList, ApiForumCategoryIdParam::getCategoryId));
    }

    @Override
    public ApiForumCategory detail(ApiForumCategoryIdParam apiForumCategoryIdParam) {
        return this.queryEntity(apiForumCategoryIdParam.getCategoryId());
    }

    @Override
    public ApiForumCategory queryEntity(String categoryId) {
        ApiForumCategory apiForumCategory = this.getById(categoryId);
        if(ObjectUtil.isEmpty(apiForumCategory)) {
            throw new CommonException("论坛分类表不存在，categoryId值为：{}", categoryId);
        }
        return apiForumCategory;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiForumCategoryEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "论坛分类表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiForumCategoryEditParam.class).sheet("论坛分类表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 论坛分类表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "论坛分类表导入模板下载失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public JSONObject importData(MultipartFile file) {
        try {
            int successCount = 0;
            int errorCount = 0;
            JSONArray errorDetail = JSONUtil.createArray();
            // 创建临时文件
            File tempFile = FileUtil.writeBytes(file.getBytes(), FileUtil.file(FileUtil.getTmpDir() +
                    FileUtil.FILE_SEPARATOR + "apiForumCategoryImportTemplate.xlsx"));
            // 读取excel
            List<ApiForumCategoryEditParam> apiForumCategoryEditParamList =  EasyExcel.read(tempFile).head(ApiForumCategoryEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiForumCategory> allDataList = this.list();
            for (int i = 0; i < apiForumCategoryEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiForumCategoryEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiForumCategoryEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 论坛分类表导入失败：", e);
            throw new CommonException("论坛分类表导入失败");
        }
    }

    public JSONObject doImport(List<ApiForumCategory> allDataList, ApiForumCategoryEditParam apiForumCategoryEditParam, int i) {
        String categoryId = apiForumCategoryEditParam.getCategoryId();
        String categoryName = apiForumCategoryEditParam.getCategoryName();
        if(ObjectUtil.hasEmpty(categoryId, categoryName)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiForumCategory::getCategoryId).indexOf(apiForumCategoryEditParam.getCategoryId());
                ApiForumCategory apiForumCategory;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiForumCategory = new ApiForumCategory();
                } else {
                    apiForumCategory = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiForumCategoryEditParam, apiForumCategory);
                if(isAdd) {
                    allDataList.add(apiForumCategory);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiForumCategory);
                }
                this.saveOrUpdate(apiForumCategory);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiForumCategoryIdParam> apiForumCategoryIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiForumCategoryEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiForumCategoryIdParamList)) {
            List<String> categoryIdList = CollStreamUtil.toList(apiForumCategoryIdParamList, ApiForumCategoryIdParam::getCategoryId);
            dataList = BeanUtil.copyToList(this.listByIds(categoryIdList), ApiForumCategoryEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiForumCategoryEditParam.class);
         }
         String fileName = "论坛分类表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiForumCategoryEditParam.class).sheet("论坛分类表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 论坛分类表导出失败：", e);
         CommonResponseUtil.renderError(response, "论坛分类表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
