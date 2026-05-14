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
package vip.xiaonuo.biz.modular.apimetadata.service.impl;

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
import vip.xiaonuo.biz.modular.apimetadata.entity.ApiMetadata;
import vip.xiaonuo.biz.modular.apimetadata.mapper.ApiMetadataMapper;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataAddParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataEditParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataIdParam;
import vip.xiaonuo.biz.modular.apimetadata.param.ApiMetadataPageParam;
import vip.xiaonuo.biz.modular.apimetadata.service.ApiMetadataService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * API元数据表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:05
 **/
@Service
public class ApiMetadataServiceImpl extends ServiceImpl<ApiMetadataMapper, ApiMetadata> implements ApiMetadataService {

    @Override
    public Page<ApiMetadata> page(ApiMetadataPageParam apiMetadataPageParam) {
        QueryWrapper<ApiMetadata> queryWrapper = new QueryWrapper<ApiMetadata>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiMetadataPageParam.getApiName())) {
            queryWrapper.lambda().like(ApiMetadata::getApiName, apiMetadataPageParam.getApiName());
        }
        if(ObjectUtil.isNotEmpty(apiMetadataPageParam.getCategoryId())) {
            queryWrapper.lambda().eq(ApiMetadata::getCategoryId, apiMetadataPageParam.getCategoryId());
        }
        if(ObjectUtil.isNotEmpty(apiMetadataPageParam.getTags())) {
            queryWrapper.lambda().like(ApiMetadata::getTags, apiMetadataPageParam.getTags());
        }
        if(ObjectUtil.isAllNotEmpty(apiMetadataPageParam.getSortField(), apiMetadataPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiMetadataPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiMetadataPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiMetadataPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiMetadata::getApiId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiMetadataAddParam apiMetadataAddParam) {
        ApiMetadata apiMetadata = BeanUtil.toBean(apiMetadataAddParam, ApiMetadata.class);
        this.save(apiMetadata);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiMetadataEditParam apiMetadataEditParam) {
        ApiMetadata apiMetadata = this.queryEntity(apiMetadataEditParam.getApiId());
        BeanUtil.copyProperties(apiMetadataEditParam, apiMetadata);
        this.updateById(apiMetadata);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiMetadataIdParam> apiMetadataIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiMetadataIdParamList, ApiMetadataIdParam::getApiId));
    }

    @Override
    public ApiMetadata detail(ApiMetadataIdParam apiMetadataIdParam) {
        return this.queryEntity(apiMetadataIdParam.getApiId());
    }

    @Override
    public ApiMetadata queryEntity(String apiId) {
        ApiMetadata apiMetadata = this.getById(apiId);
        if(ObjectUtil.isEmpty(apiMetadata)) {
            throw new CommonException("API元数据表不存在，apiId值为：{}", apiId);
        }
        return apiMetadata;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiMetadataEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "API元数据表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiMetadataEditParam.class).sheet("API元数据表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API元数据表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "API元数据表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiMetadataImportTemplate.xlsx"));
            // 读取excel
            List<ApiMetadataEditParam> apiMetadataEditParamList =  EasyExcel.read(tempFile).head(ApiMetadataEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiMetadata> allDataList = this.list();
            for (int i = 0; i < apiMetadataEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiMetadataEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiMetadataEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> API元数据表导入失败：", e);
            throw new CommonException("API元数据表导入失败");
        }
    }

    public JSONObject doImport(List<ApiMetadata> allDataList, ApiMetadataEditParam apiMetadataEditParam, int i) {
        String apiId = apiMetadataEditParam.getApiId();
        String apiName = apiMetadataEditParam.getApiName();
        String tags = apiMetadataEditParam.getTags();
        if(ObjectUtil.hasEmpty(apiId, apiName, tags)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiMetadata::getApiId).indexOf(apiMetadataEditParam.getApiId());
                ApiMetadata apiMetadata;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiMetadata = new ApiMetadata();
                } else {
                    apiMetadata = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiMetadataEditParam, apiMetadata);
                if(isAdd) {
                    allDataList.add(apiMetadata);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiMetadata);
                }
                this.saveOrUpdate(apiMetadata);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiMetadataIdParam> apiMetadataIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiMetadataEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiMetadataIdParamList)) {
            List<String> apiIdList = CollStreamUtil.toList(apiMetadataIdParamList, ApiMetadataIdParam::getApiId);
            dataList = BeanUtil.copyToList(this.listByIds(apiIdList), ApiMetadataEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiMetadataEditParam.class);
         }
         String fileName = "API元数据表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiMetadataEditParam.class).sheet("API元数据表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API元数据表导出失败：", e);
         CommonResponseUtil.renderError(response, "API元数据表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
