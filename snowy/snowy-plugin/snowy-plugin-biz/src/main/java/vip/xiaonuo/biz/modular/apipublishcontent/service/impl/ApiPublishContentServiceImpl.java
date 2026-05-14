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
package vip.xiaonuo.biz.modular.apipublishcontent.service.impl;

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
import vip.xiaonuo.biz.modular.apipublishcontent.entity.ApiPublishContent;
import vip.xiaonuo.biz.modular.apipublishcontent.mapper.ApiPublishContentMapper;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentAddParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentEditParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentIdParam;
import vip.xiaonuo.biz.modular.apipublishcontent.param.ApiPublishContentPageParam;
import vip.xiaonuo.biz.modular.apipublishcontent.service.ApiPublishContentService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 发布内容表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:22
 **/
@Service
public class ApiPublishContentServiceImpl extends ServiceImpl<ApiPublishContentMapper, ApiPublishContent> implements ApiPublishContentService {

    @Override
    public Page<ApiPublishContent> page(ApiPublishContentPageParam apiPublishContentPageParam) {
        QueryWrapper<ApiPublishContent> queryWrapper = new QueryWrapper<ApiPublishContent>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiPublishContentPageParam.getUserId())) {
            queryWrapper.lambda().like(ApiPublishContent::getUserId, apiPublishContentPageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiPublishContentPageParam.getPublishType())) {
            queryWrapper.lambda().eq(ApiPublishContent::getPublishType, apiPublishContentPageParam.getPublishType());
        }
        if(ObjectUtil.isNotEmpty(apiPublishContentPageParam.getRelatedId())) {
            queryWrapper.lambda().like(ApiPublishContent::getRelatedId, apiPublishContentPageParam.getRelatedId());
        }
        if(ObjectUtil.isNotEmpty(apiPublishContentPageParam.getAuditStatus())) {
            queryWrapper.lambda().eq(ApiPublishContent::getAuditStatus, apiPublishContentPageParam.getAuditStatus());
        }
        if(ObjectUtil.isAllNotEmpty(apiPublishContentPageParam.getSortField(), apiPublishContentPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiPublishContentPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiPublishContentPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiPublishContentPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiPublishContent::getPublishId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiPublishContentAddParam apiPublishContentAddParam) {
        ApiPublishContent apiPublishContent = BeanUtil.toBean(apiPublishContentAddParam, ApiPublishContent.class);
        this.save(apiPublishContent);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiPublishContentEditParam apiPublishContentEditParam) {
        ApiPublishContent apiPublishContent = this.queryEntity(apiPublishContentEditParam.getPublishId());
        BeanUtil.copyProperties(apiPublishContentEditParam, apiPublishContent);
        this.updateById(apiPublishContent);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiPublishContentIdParam> apiPublishContentIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiPublishContentIdParamList, ApiPublishContentIdParam::getPublishId));
    }

    @Override
    public ApiPublishContent detail(ApiPublishContentIdParam apiPublishContentIdParam) {
        return this.queryEntity(apiPublishContentIdParam.getPublishId());
    }

    @Override
    public ApiPublishContent queryEntity(String publishId) {
        ApiPublishContent apiPublishContent = this.getById(publishId);
        if(ObjectUtil.isEmpty(apiPublishContent)) {
            throw new CommonException("发布内容表不存在，publishId值为：{}", publishId);
        }
        return apiPublishContent;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiPublishContentEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "发布内容表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiPublishContentEditParam.class).sheet("发布内容表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 发布内容表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "发布内容表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiPublishContentImportTemplate.xlsx"));
            // 读取excel
            List<ApiPublishContentEditParam> apiPublishContentEditParamList =  EasyExcel.read(tempFile).head(ApiPublishContentEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiPublishContent> allDataList = this.list();
            for (int i = 0; i < apiPublishContentEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiPublishContentEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiPublishContentEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 发布内容表导入失败：", e);
            throw new CommonException("发布内容表导入失败");
        }
    }

    public JSONObject doImport(List<ApiPublishContent> allDataList, ApiPublishContentEditParam apiPublishContentEditParam, int i) {
        String publishId = apiPublishContentEditParam.getPublishId();
        if(ObjectUtil.hasEmpty(publishId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiPublishContent::getPublishId).indexOf(apiPublishContentEditParam.getPublishId());
                ApiPublishContent apiPublishContent;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiPublishContent = new ApiPublishContent();
                } else {
                    apiPublishContent = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiPublishContentEditParam, apiPublishContent);
                if(isAdd) {
                    allDataList.add(apiPublishContent);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiPublishContent);
                }
                this.saveOrUpdate(apiPublishContent);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiPublishContentIdParam> apiPublishContentIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiPublishContentEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiPublishContentIdParamList)) {
            List<String> publishIdList = CollStreamUtil.toList(apiPublishContentIdParamList, ApiPublishContentIdParam::getPublishId);
            dataList = BeanUtil.copyToList(this.listByIds(publishIdList), ApiPublishContentEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiPublishContentEditParam.class);
         }
         String fileName = "发布内容表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiPublishContentEditParam.class).sheet("发布内容表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 发布内容表导出失败：", e);
         CommonResponseUtil.renderError(response, "发布内容表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
