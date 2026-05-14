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
package vip.xiaonuo.biz.modular.apiusersubscribe.service.impl;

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
import vip.xiaonuo.biz.modular.apiusersubscribe.entity.ApiUserSubscribe;
import vip.xiaonuo.biz.modular.apiusersubscribe.mapper.ApiUserSubscribeMapper;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeAddParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeEditParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribeIdParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.param.ApiUserSubscribePageParam;
import vip.xiaonuo.biz.modular.apiusersubscribe.service.ApiUserSubscribeService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 用户订阅表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:07
 **/
@Service
public class ApiUserSubscribeServiceImpl extends ServiceImpl<ApiUserSubscribeMapper, ApiUserSubscribe> implements ApiUserSubscribeService {

    @Override
    public Page<ApiUserSubscribe> page(ApiUserSubscribePageParam apiUserSubscribePageParam) {
        QueryWrapper<ApiUserSubscribe> queryWrapper = new QueryWrapper<ApiUserSubscribe>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiUserSubscribePageParam.getUserId())) {
            queryWrapper.lambda().like(ApiUserSubscribe::getUserId, apiUserSubscribePageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiUserSubscribePageParam.getApiId())) {
            queryWrapper.lambda().like(ApiUserSubscribe::getApiId, apiUserSubscribePageParam.getApiId());
        }
        if(ObjectUtil.isNotEmpty(apiUserSubscribePageParam.getStatus())) {
            queryWrapper.lambda().eq(ApiUserSubscribe::getStatus, apiUserSubscribePageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(apiUserSubscribePageParam.getSortField(), apiUserSubscribePageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiUserSubscribePageParam.getSortOrder());
            queryWrapper.orderBy(true, apiUserSubscribePageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiUserSubscribePageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiUserSubscribe::getSubscribeId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiUserSubscribeAddParam apiUserSubscribeAddParam) {
        ApiUserSubscribe apiUserSubscribe = BeanUtil.toBean(apiUserSubscribeAddParam, ApiUserSubscribe.class);
        this.save(apiUserSubscribe);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiUserSubscribeEditParam apiUserSubscribeEditParam) {
        ApiUserSubscribe apiUserSubscribe = this.queryEntity(apiUserSubscribeEditParam.getSubscribeId());
        BeanUtil.copyProperties(apiUserSubscribeEditParam, apiUserSubscribe);
        this.updateById(apiUserSubscribe);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiUserSubscribeIdParam> apiUserSubscribeIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiUserSubscribeIdParamList, ApiUserSubscribeIdParam::getSubscribeId));
    }

    @Override
    public ApiUserSubscribe detail(ApiUserSubscribeIdParam apiUserSubscribeIdParam) {
        return this.queryEntity(apiUserSubscribeIdParam.getSubscribeId());
    }

    @Override
    public ApiUserSubscribe queryEntity(String subscribeId) {
        ApiUserSubscribe apiUserSubscribe = this.getById(subscribeId);
        if(ObjectUtil.isEmpty(apiUserSubscribe)) {
            throw new CommonException("用户订阅表不存在，subscribeId值为：{}", subscribeId);
        }
        return apiUserSubscribe;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiUserSubscribeEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "用户订阅表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiUserSubscribeEditParam.class).sheet("用户订阅表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户订阅表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "用户订阅表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiUserSubscribeImportTemplate.xlsx"));
            // 读取excel
            List<ApiUserSubscribeEditParam> apiUserSubscribeEditParamList =  EasyExcel.read(tempFile).head(ApiUserSubscribeEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiUserSubscribe> allDataList = this.list();
            for (int i = 0; i < apiUserSubscribeEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiUserSubscribeEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiUserSubscribeEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 用户订阅表导入失败：", e);
            throw new CommonException("用户订阅表导入失败");
        }
    }

    public JSONObject doImport(List<ApiUserSubscribe> allDataList, ApiUserSubscribeEditParam apiUserSubscribeEditParam, int i) {
        String subscribeId = apiUserSubscribeEditParam.getSubscribeId();
        if(ObjectUtil.hasEmpty(subscribeId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiUserSubscribe::getSubscribeId).indexOf(apiUserSubscribeEditParam.getSubscribeId());
                ApiUserSubscribe apiUserSubscribe;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiUserSubscribe = new ApiUserSubscribe();
                } else {
                    apiUserSubscribe = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiUserSubscribeEditParam, apiUserSubscribe);
                if(isAdd) {
                    allDataList.add(apiUserSubscribe);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiUserSubscribe);
                }
                this.saveOrUpdate(apiUserSubscribe);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiUserSubscribeIdParam> apiUserSubscribeIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiUserSubscribeEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiUserSubscribeIdParamList)) {
            List<String> subscribeIdList = CollStreamUtil.toList(apiUserSubscribeIdParamList, ApiUserSubscribeIdParam::getSubscribeId);
            dataList = BeanUtil.copyToList(this.listByIds(subscribeIdList), ApiUserSubscribeEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiUserSubscribeEditParam.class);
         }
         String fileName = "用户订阅表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiUserSubscribeEditParam.class).sheet("用户订阅表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户订阅表导出失败：", e);
         CommonResponseUtil.renderError(response, "用户订阅表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
