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
package vip.xiaonuo.biz.modular.apicategory.service.impl;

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
import vip.xiaonuo.biz.modular.apicategory.entity.ApiCategory;
import vip.xiaonuo.biz.modular.apicategory.mapper.ApiCategoryMapper;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryAddParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryEditParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryIdParam;
import vip.xiaonuo.biz.modular.apicategory.param.ApiCategoryPageParam;
import vip.xiaonuo.biz.modular.apicategory.service.ApiCategoryService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * API分类表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:01
 **/
@Service
public class ApiCategoryServiceImpl extends ServiceImpl<ApiCategoryMapper, ApiCategory> implements ApiCategoryService {

    @Override
    public Page<ApiCategory> page(ApiCategoryPageParam apiCategoryPageParam) {
        QueryWrapper<ApiCategory> queryWrapper = new QueryWrapper<ApiCategory>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiCategoryPageParam.getCategoryName())) {
            queryWrapper.lambda().eq(ApiCategory::getCategoryName, apiCategoryPageParam.getCategoryName());
        }
        if(ObjectUtil.isAllNotEmpty(apiCategoryPageParam.getSortField(), apiCategoryPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiCategoryPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiCategoryPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiCategoryPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiCategory::getCategoryId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiCategoryAddParam apiCategoryAddParam) {
        ApiCategory apiCategory = BeanUtil.toBean(apiCategoryAddParam, ApiCategory.class);
        this.save(apiCategory);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiCategoryEditParam apiCategoryEditParam) {
        ApiCategory apiCategory = this.queryEntity(apiCategoryEditParam.getCategoryId());
        BeanUtil.copyProperties(apiCategoryEditParam, apiCategory);
        this.updateById(apiCategory);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiCategoryIdParam> apiCategoryIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiCategoryIdParamList, ApiCategoryIdParam::getCategoryId));
    }

    @Override
    public ApiCategory detail(ApiCategoryIdParam apiCategoryIdParam) {
        return this.queryEntity(apiCategoryIdParam.getCategoryId());
    }

    @Override
    public ApiCategory queryEntity(String categoryId) {
        ApiCategory apiCategory = this.getById(categoryId);
        if(ObjectUtil.isEmpty(apiCategory)) {
            throw new CommonException("API分类表不存在，categoryId值为：{}", categoryId);
        }
        return apiCategory;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCategoryEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "API分类表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCategoryEditParam.class).sheet("API分类表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API分类表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "API分类表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiCategoryImportTemplate.xlsx"));
            // 读取excel
            List<ApiCategoryEditParam> apiCategoryEditParamList =  EasyExcel.read(tempFile).head(ApiCategoryEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiCategory> allDataList = this.list();
            for (int i = 0; i < apiCategoryEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiCategoryEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiCategoryEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> API分类表导入失败：", e);
            throw new CommonException("API分类表导入失败");
        }
    }

    public JSONObject doImport(List<ApiCategory> allDataList, ApiCategoryEditParam apiCategoryEditParam, int i) {
        String categoryId = apiCategoryEditParam.getCategoryId();
        String categoryName = apiCategoryEditParam.getCategoryName();
        if(ObjectUtil.hasEmpty(categoryId, categoryName)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiCategory::getCategoryId).indexOf(apiCategoryEditParam.getCategoryId());
                ApiCategory apiCategory;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiCategory = new ApiCategory();
                } else {
                    apiCategory = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiCategoryEditParam, apiCategory);
                if(isAdd) {
                    allDataList.add(apiCategory);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiCategory);
                }
                this.saveOrUpdate(apiCategory);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiCategoryIdParam> apiCategoryIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCategoryEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiCategoryIdParamList)) {
            List<String> categoryIdList = CollStreamUtil.toList(apiCategoryIdParamList, ApiCategoryIdParam::getCategoryId);
            dataList = BeanUtil.copyToList(this.listByIds(categoryIdList), ApiCategoryEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiCategoryEditParam.class);
         }
         String fileName = "API分类表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCategoryEditParam.class).sheet("API分类表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API分类表导出失败：", e);
         CommonResponseUtil.renderError(response, "API分类表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
