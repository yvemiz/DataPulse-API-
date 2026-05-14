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
package vip.xiaonuo.biz.modular.apirecommendcache.service.impl;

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
import vip.xiaonuo.biz.modular.apirecommendcache.entity.ApiRecommendCache;
import vip.xiaonuo.biz.modular.apirecommendcache.mapper.ApiRecommendCacheMapper;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheAddParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheEditParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCacheIdParam;
import vip.xiaonuo.biz.modular.apirecommendcache.param.ApiRecommendCachePageParam;
import vip.xiaonuo.biz.modular.apirecommendcache.service.ApiRecommendCacheService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 推荐结果缓存表Service接口实现类
 *
 * @author yy
 * @date  2025/12/05 09:18
 **/
@Service
public class ApiRecommendCacheServiceImpl extends ServiceImpl<ApiRecommendCacheMapper, ApiRecommendCache> implements ApiRecommendCacheService {

    @Override
    public Page<ApiRecommendCache> page(ApiRecommendCachePageParam apiRecommendCachePageParam) {
        QueryWrapper<ApiRecommendCache> queryWrapper = new QueryWrapper<ApiRecommendCache>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiRecommendCachePageParam.getUserId())) {
            queryWrapper.lambda().like(ApiRecommendCache::getUserId, apiRecommendCachePageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiRecommendCachePageParam.getStartExpireTime()) && ObjectUtil.isNotEmpty(apiRecommendCachePageParam.getEndExpireTime())) {
            queryWrapper.lambda().between(ApiRecommendCache::getExpireTime, apiRecommendCachePageParam.getStartExpireTime(), apiRecommendCachePageParam.getEndExpireTime());
        }
        if(ObjectUtil.isAllNotEmpty(apiRecommendCachePageParam.getSortField(), apiRecommendCachePageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiRecommendCachePageParam.getSortOrder());
            queryWrapper.orderBy(true, apiRecommendCachePageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiRecommendCachePageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiRecommendCache::getCacheId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiRecommendCacheAddParam apiRecommendCacheAddParam) {
        ApiRecommendCache apiRecommendCache = BeanUtil.toBean(apiRecommendCacheAddParam, ApiRecommendCache.class);
        this.save(apiRecommendCache);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiRecommendCacheEditParam apiRecommendCacheEditParam) {
        ApiRecommendCache apiRecommendCache = this.queryEntity(apiRecommendCacheEditParam.getCacheId());
        BeanUtil.copyProperties(apiRecommendCacheEditParam, apiRecommendCache);
        this.updateById(apiRecommendCache);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiRecommendCacheIdParamList, ApiRecommendCacheIdParam::getCacheId));
    }

    @Override
    public ApiRecommendCache detail(ApiRecommendCacheIdParam apiRecommendCacheIdParam) {
        return this.queryEntity(apiRecommendCacheIdParam.getCacheId());
    }

    @Override
    public ApiRecommendCache queryEntity(String cacheId) {
        ApiRecommendCache apiRecommendCache = this.getById(cacheId);
        if(ObjectUtil.isEmpty(apiRecommendCache)) {
            throw new CommonException("推荐结果缓存表不存在，cacheId值为：{}", cacheId);
        }
        return apiRecommendCache;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiRecommendCacheEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "推荐结果缓存表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiRecommendCacheEditParam.class).sheet("推荐结果缓存表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 推荐结果缓存表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "推荐结果缓存表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiRecommendCacheImportTemplate.xlsx"));
            // 读取excel
            List<ApiRecommendCacheEditParam> apiRecommendCacheEditParamList =  EasyExcel.read(tempFile).head(ApiRecommendCacheEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiRecommendCache> allDataList = this.list();
            for (int i = 0; i < apiRecommendCacheEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiRecommendCacheEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiRecommendCacheEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 推荐结果缓存表导入失败：", e);
            throw new CommonException("推荐结果缓存表导入失败");
        }
    }

    public JSONObject doImport(List<ApiRecommendCache> allDataList, ApiRecommendCacheEditParam apiRecommendCacheEditParam, int i) {
        String cacheId = apiRecommendCacheEditParam.getCacheId();
        if(ObjectUtil.hasEmpty(cacheId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiRecommendCache::getCacheId).indexOf(apiRecommendCacheEditParam.getCacheId());
                ApiRecommendCache apiRecommendCache;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiRecommendCache = new ApiRecommendCache();
                } else {
                    apiRecommendCache = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiRecommendCacheEditParam, apiRecommendCache);
                if(isAdd) {
                    allDataList.add(apiRecommendCache);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiRecommendCache);
                }
                this.saveOrUpdate(apiRecommendCache);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiRecommendCacheIdParam> apiRecommendCacheIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiRecommendCacheEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiRecommendCacheIdParamList)) {
            List<String> cacheIdList = CollStreamUtil.toList(apiRecommendCacheIdParamList, ApiRecommendCacheIdParam::getCacheId);
            dataList = BeanUtil.copyToList(this.listByIds(cacheIdList), ApiRecommendCacheEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiRecommendCacheEditParam.class);
         }
         String fileName = "推荐结果缓存表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiRecommendCacheEditParam.class).sheet("推荐结果缓存表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 推荐结果缓存表导出失败：", e);
         CommonResponseUtil.renderError(response, "推荐结果缓存表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
