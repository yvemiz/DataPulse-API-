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
package vip.xiaonuo.biz.modular.apimessage.service.impl;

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
import vip.xiaonuo.biz.modular.apimessage.entity.ApiMessage;
import vip.xiaonuo.biz.modular.apimessage.mapper.ApiMessageMapper;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageAddParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageEditParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessageIdParam;
import vip.xiaonuo.biz.modular.apimessage.param.ApiMessagePageParam;
import vip.xiaonuo.biz.modular.apimessage.service.ApiMessageService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 消息表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:24
 **/
@Service
public class ApiMessageServiceImpl extends ServiceImpl<ApiMessageMapper, ApiMessage> implements ApiMessageService {

    @Override
    public Page<ApiMessage> page(ApiMessagePageParam apiMessagePageParam) {
        QueryWrapper<ApiMessage> queryWrapper = new QueryWrapper<ApiMessage>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiMessagePageParam.getSenderId())) {
            queryWrapper.lambda().like(ApiMessage::getSenderId, apiMessagePageParam.getSenderId());
        }
        if(ObjectUtil.isNotEmpty(apiMessagePageParam.getReceiverId())) {
            queryWrapper.lambda().like(ApiMessage::getReceiverId, apiMessagePageParam.getReceiverId());
        }
        if(ObjectUtil.isNotEmpty(apiMessagePageParam.getMessageType())) {
            queryWrapper.lambda().eq(ApiMessage::getMessageType, apiMessagePageParam.getMessageType());
        }
        if(ObjectUtil.isNotEmpty(apiMessagePageParam.getRelatedId())) {
            queryWrapper.lambda().like(ApiMessage::getRelatedId, apiMessagePageParam.getRelatedId());
        }
        if(ObjectUtil.isNotEmpty(apiMessagePageParam.getIsRead())) {
            queryWrapper.lambda().eq(ApiMessage::getIsRead, apiMessagePageParam.getIsRead());
        }
        if(ObjectUtil.isAllNotEmpty(apiMessagePageParam.getSortField(), apiMessagePageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiMessagePageParam.getSortOrder());
            queryWrapper.orderBy(true, apiMessagePageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiMessagePageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiMessage::getMessageId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiMessageAddParam apiMessageAddParam) {
        ApiMessage apiMessage = BeanUtil.toBean(apiMessageAddParam, ApiMessage.class);
        this.save(apiMessage);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiMessageEditParam apiMessageEditParam) {
        ApiMessage apiMessage = this.queryEntity(apiMessageEditParam.getMessageId());
        BeanUtil.copyProperties(apiMessageEditParam, apiMessage);
        this.updateById(apiMessage);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiMessageIdParam> apiMessageIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiMessageIdParamList, ApiMessageIdParam::getMessageId));
    }

    @Override
    public ApiMessage detail(ApiMessageIdParam apiMessageIdParam) {
        return this.queryEntity(apiMessageIdParam.getMessageId());
    }

    @Override
    public ApiMessage queryEntity(String messageId) {
        ApiMessage apiMessage = this.getById(messageId);
        if(ObjectUtil.isEmpty(apiMessage)) {
            throw new CommonException("消息表不存在，messageId值为：{}", messageId);
        }
        return apiMessage;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiMessageEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "消息表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiMessageEditParam.class).sheet("消息表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 消息表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "消息表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiMessageImportTemplate.xlsx"));
            // 读取excel
            List<ApiMessageEditParam> apiMessageEditParamList =  EasyExcel.read(tempFile).head(ApiMessageEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiMessage> allDataList = this.list();
            for (int i = 0; i < apiMessageEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiMessageEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiMessageEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 消息表导入失败：", e);
            throw new CommonException("消息表导入失败");
        }
    }

    public JSONObject doImport(List<ApiMessage> allDataList, ApiMessageEditParam apiMessageEditParam, int i) {
        String messageId = apiMessageEditParam.getMessageId();
        if(ObjectUtil.hasEmpty(messageId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiMessage::getMessageId).indexOf(apiMessageEditParam.getMessageId());
                ApiMessage apiMessage;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiMessage = new ApiMessage();
                } else {
                    apiMessage = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiMessageEditParam, apiMessage);
                if(isAdd) {
                    allDataList.add(apiMessage);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiMessage);
                }
                this.saveOrUpdate(apiMessage);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiMessageIdParam> apiMessageIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiMessageEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiMessageIdParamList)) {
            List<String> messageIdList = CollStreamUtil.toList(apiMessageIdParamList, ApiMessageIdParam::getMessageId);
            dataList = BeanUtil.copyToList(this.listByIds(messageIdList), ApiMessageEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiMessageEditParam.class);
         }
         String fileName = "消息表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiMessageEditParam.class).sheet("消息表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 消息表导出失败：", e);
         CommonResponseUtil.renderError(response, "消息表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
