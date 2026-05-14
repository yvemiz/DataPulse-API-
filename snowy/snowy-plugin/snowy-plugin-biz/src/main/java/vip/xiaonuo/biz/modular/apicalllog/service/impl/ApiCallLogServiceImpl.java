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
package vip.xiaonuo.biz.modular.apicalllog.service.impl;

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
import vip.xiaonuo.biz.modular.apicalllog.entity.ApiCallLog;
import vip.xiaonuo.biz.modular.apicalllog.mapper.ApiCallLogMapper;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogAddParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogEditParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogIdParam;
import vip.xiaonuo.biz.modular.apicalllog.param.ApiCallLogPageParam;
import vip.xiaonuo.biz.modular.apicalllog.service.ApiCallLogService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * API调用记录表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:08
 **/
@Service
public class ApiCallLogServiceImpl extends ServiceImpl<ApiCallLogMapper, ApiCallLog> implements ApiCallLogService {

    @Override
    public Page<ApiCallLog> page(ApiCallLogPageParam apiCallLogPageParam) {
        QueryWrapper<ApiCallLog> queryWrapper = new QueryWrapper<ApiCallLog>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiCallLogPageParam.getUserId())) {
            queryWrapper.lambda().like(ApiCallLog::getUserId, apiCallLogPageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiCallLogPageParam.getApiId())) {
            queryWrapper.lambda().like(ApiCallLog::getApiId, apiCallLogPageParam.getApiId());
        }
        if(ObjectUtil.isNotEmpty(apiCallLogPageParam.getStartCallTime()) && ObjectUtil.isNotEmpty(apiCallLogPageParam.getEndCallTime())) {
            queryWrapper.lambda().between(ApiCallLog::getCallTime, apiCallLogPageParam.getStartCallTime(), apiCallLogPageParam.getEndCallTime());
        }
        if(ObjectUtil.isAllNotEmpty(apiCallLogPageParam.getSortField(), apiCallLogPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiCallLogPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiCallLogPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiCallLogPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiCallLog::getLogId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiCallLogAddParam apiCallLogAddParam) {
        ApiCallLog apiCallLog = BeanUtil.toBean(apiCallLogAddParam, ApiCallLog.class);
        this.save(apiCallLog);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiCallLogEditParam apiCallLogEditParam) {
        ApiCallLog apiCallLog = this.queryEntity(apiCallLogEditParam.getLogId());
        BeanUtil.copyProperties(apiCallLogEditParam, apiCallLog);
        this.updateById(apiCallLog);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiCallLogIdParam> apiCallLogIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiCallLogIdParamList, ApiCallLogIdParam::getLogId));
    }

    @Override
    public ApiCallLog detail(ApiCallLogIdParam apiCallLogIdParam) {
        return this.queryEntity(apiCallLogIdParam.getLogId());
    }

    @Override
    public ApiCallLog queryEntity(String logId) {
        ApiCallLog apiCallLog = this.getById(logId);
        if(ObjectUtil.isEmpty(apiCallLog)) {
            throw new CommonException("API调用记录表不存在，logId值为：{}", logId);
        }
        return apiCallLog;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCallLogEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "API调用记录表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCallLogEditParam.class).sheet("API调用记录表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API调用记录表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "API调用记录表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiCallLogImportTemplate.xlsx"));
            // 读取excel
            List<ApiCallLogEditParam> apiCallLogEditParamList =  EasyExcel.read(tempFile).head(ApiCallLogEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiCallLog> allDataList = this.list();
            for (int i = 0; i < apiCallLogEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiCallLogEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiCallLogEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> API调用记录表导入失败：", e);
            throw new CommonException("API调用记录表导入失败");
        }
    }

    public JSONObject doImport(List<ApiCallLog> allDataList, ApiCallLogEditParam apiCallLogEditParam, int i) {
        String logId = apiCallLogEditParam.getLogId();
        if(ObjectUtil.hasEmpty(logId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiCallLog::getLogId).indexOf(apiCallLogEditParam.getLogId());
                ApiCallLog apiCallLog;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiCallLog = new ApiCallLog();
                } else {
                    apiCallLog = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiCallLogEditParam, apiCallLog);
                if(isAdd) {
                    allDataList.add(apiCallLog);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiCallLog);
                }
                this.saveOrUpdate(apiCallLog);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiCallLogIdParam> apiCallLogIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCallLogEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiCallLogIdParamList)) {
            List<String> logIdList = CollStreamUtil.toList(apiCallLogIdParamList, ApiCallLogIdParam::getLogId);
            dataList = BeanUtil.copyToList(this.listByIds(logIdList), ApiCallLogEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiCallLogEditParam.class);
         }
         String fileName = "API调用记录表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCallLogEditParam.class).sheet("API调用记录表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API调用记录表导出失败：", e);
         CommonResponseUtil.renderError(response, "API调用记录表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
