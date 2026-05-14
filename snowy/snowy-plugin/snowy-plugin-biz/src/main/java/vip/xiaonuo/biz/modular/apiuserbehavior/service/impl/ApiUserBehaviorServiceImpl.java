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
package vip.xiaonuo.biz.modular.apiuserbehavior.service.impl;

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
import vip.xiaonuo.biz.modular.apiuserbehavior.entity.ApiUserBehavior;
import vip.xiaonuo.biz.modular.apiuserbehavior.mapper.ApiUserBehaviorMapper;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorAddParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorEditParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorIdParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.param.ApiUserBehaviorPageParam;
import vip.xiaonuo.biz.modular.apiuserbehavior.service.ApiUserBehaviorService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 用户行为表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:11
 **/
@Service
public class ApiUserBehaviorServiceImpl extends ServiceImpl<ApiUserBehaviorMapper, ApiUserBehavior> implements ApiUserBehaviorService {

    @Override
    public Page<ApiUserBehavior> page(ApiUserBehaviorPageParam apiUserBehaviorPageParam) {
        QueryWrapper<ApiUserBehavior> queryWrapper = new QueryWrapper<ApiUserBehavior>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiUserBehaviorPageParam.getUserId())) {
            queryWrapper.lambda().like(ApiUserBehavior::getUserId, apiUserBehaviorPageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiUserBehaviorPageParam.getBehaviorType())) {
            queryWrapper.lambda().eq(ApiUserBehavior::getBehaviorType, apiUserBehaviorPageParam.getBehaviorType());
        }
        if(ObjectUtil.isNotEmpty(apiUserBehaviorPageParam.getStartBehaviorTime()) && ObjectUtil.isNotEmpty(apiUserBehaviorPageParam.getEndBehaviorTime())) {
            queryWrapper.lambda().between(ApiUserBehavior::getBehaviorTime, apiUserBehaviorPageParam.getStartBehaviorTime(), apiUserBehaviorPageParam.getEndBehaviorTime());
        }
        if(ObjectUtil.isAllNotEmpty(apiUserBehaviorPageParam.getSortField(), apiUserBehaviorPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiUserBehaviorPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiUserBehaviorPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiUserBehaviorPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiUserBehavior::getBehaviorId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiUserBehaviorAddParam apiUserBehaviorAddParam) {
        ApiUserBehavior apiUserBehavior = BeanUtil.toBean(apiUserBehaviorAddParam, ApiUserBehavior.class);
        this.save(apiUserBehavior);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiUserBehaviorEditParam apiUserBehaviorEditParam) {
        ApiUserBehavior apiUserBehavior = this.queryEntity(apiUserBehaviorEditParam.getBehaviorId());
        BeanUtil.copyProperties(apiUserBehaviorEditParam, apiUserBehavior);
        this.updateById(apiUserBehavior);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiUserBehaviorIdParamList, ApiUserBehaviorIdParam::getBehaviorId));
    }

    @Override
    public ApiUserBehavior detail(ApiUserBehaviorIdParam apiUserBehaviorIdParam) {
        return this.queryEntity(apiUserBehaviorIdParam.getBehaviorId());
    }

    @Override
    public ApiUserBehavior queryEntity(String behaviorId) {
        ApiUserBehavior apiUserBehavior = this.getById(behaviorId);
        if(ObjectUtil.isEmpty(apiUserBehavior)) {
            throw new CommonException("用户行为表不存在，behaviorId值为：{}", behaviorId);
        }
        return apiUserBehavior;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiUserBehaviorEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "用户行为表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiUserBehaviorEditParam.class).sheet("用户行为表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户行为表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "用户行为表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiUserBehaviorImportTemplate.xlsx"));
            // 读取excel
            List<ApiUserBehaviorEditParam> apiUserBehaviorEditParamList =  EasyExcel.read(tempFile).head(ApiUserBehaviorEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiUserBehavior> allDataList = this.list();
            for (int i = 0; i < apiUserBehaviorEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiUserBehaviorEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiUserBehaviorEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 用户行为表导入失败：", e);
            throw new CommonException("用户行为表导入失败");
        }
    }

    public JSONObject doImport(List<ApiUserBehavior> allDataList, ApiUserBehaviorEditParam apiUserBehaviorEditParam, int i) {
        String behaviorId = apiUserBehaviorEditParam.getBehaviorId();
        if(ObjectUtil.hasEmpty(behaviorId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiUserBehavior::getBehaviorId).indexOf(apiUserBehaviorEditParam.getBehaviorId());
                ApiUserBehavior apiUserBehavior;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiUserBehavior = new ApiUserBehavior();
                } else {
                    apiUserBehavior = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiUserBehaviorEditParam, apiUserBehavior);
                if(isAdd) {
                    allDataList.add(apiUserBehavior);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiUserBehavior);
                }
                this.saveOrUpdate(apiUserBehavior);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiUserBehaviorIdParam> apiUserBehaviorIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiUserBehaviorEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiUserBehaviorIdParamList)) {
            List<String> behaviorIdList = CollStreamUtil.toList(apiUserBehaviorIdParamList, ApiUserBehaviorIdParam::getBehaviorId);
            dataList = BeanUtil.copyToList(this.listByIds(behaviorIdList), ApiUserBehaviorEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiUserBehaviorEditParam.class);
         }
         String fileName = "用户行为表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiUserBehaviorEditParam.class).sheet("用户行为表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户行为表导出失败：", e);
         CommonResponseUtil.renderError(response, "用户行为表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
