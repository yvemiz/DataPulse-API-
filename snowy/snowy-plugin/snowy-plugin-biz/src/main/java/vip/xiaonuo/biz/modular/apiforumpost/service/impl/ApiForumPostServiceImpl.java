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
package vip.xiaonuo.biz.modular.apiforumpost.service.impl;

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
import vip.xiaonuo.biz.modular.apiforumpost.entity.ApiForumPost;
import vip.xiaonuo.biz.modular.apiforumpost.mapper.ApiForumPostMapper;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostAddParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostEditParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostIdParam;
import vip.xiaonuo.biz.modular.apiforumpost.param.ApiForumPostPageParam;
import vip.xiaonuo.biz.modular.apiforumpost.service.ApiForumPostService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 论坛帖子表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:17
 **/
@Service
public class ApiForumPostServiceImpl extends ServiceImpl<ApiForumPostMapper, ApiForumPost> implements ApiForumPostService {

    @Override
    public Page<ApiForumPost> page(ApiForumPostPageParam apiForumPostPageParam) {
        QueryWrapper<ApiForumPost> queryWrapper = new QueryWrapper<ApiForumPost>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiForumPostPageParam.getCategoryId())) {
            queryWrapper.lambda().like(ApiForumPost::getCategoryId, apiForumPostPageParam.getCategoryId());
        }
        if(ObjectUtil.isNotEmpty(apiForumPostPageParam.getUserId())) {
            queryWrapper.lambda().like(ApiForumPost::getUserId, apiForumPostPageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiForumPostPageParam.getStatus())) {
            queryWrapper.lambda().eq(ApiForumPost::getStatus, apiForumPostPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(apiForumPostPageParam.getSortField(), apiForumPostPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiForumPostPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiForumPostPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiForumPostPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiForumPost::getPostId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiForumPostAddParam apiForumPostAddParam) {
        ApiForumPost apiForumPost = BeanUtil.toBean(apiForumPostAddParam, ApiForumPost.class);
        this.save(apiForumPost);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiForumPostEditParam apiForumPostEditParam) {
        ApiForumPost apiForumPost = this.queryEntity(apiForumPostEditParam.getPostId());
        BeanUtil.copyProperties(apiForumPostEditParam, apiForumPost);
        this.updateById(apiForumPost);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiForumPostIdParam> apiForumPostIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiForumPostIdParamList, ApiForumPostIdParam::getPostId));
    }

    @Override
    public ApiForumPost detail(ApiForumPostIdParam apiForumPostIdParam) {
        return this.queryEntity(apiForumPostIdParam.getPostId());
    }

    @Override
    public ApiForumPost queryEntity(String postId) {
        ApiForumPost apiForumPost = this.getById(postId);
        if(ObjectUtil.isEmpty(apiForumPost)) {
            throw new CommonException("论坛帖子表不存在，postId值为：{}", postId);
        }
        return apiForumPost;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiForumPostEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "论坛帖子表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiForumPostEditParam.class).sheet("论坛帖子表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 论坛帖子表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "论坛帖子表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiForumPostImportTemplate.xlsx"));
            // 读取excel
            List<ApiForumPostEditParam> apiForumPostEditParamList =  EasyExcel.read(tempFile).head(ApiForumPostEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiForumPost> allDataList = this.list();
            for (int i = 0; i < apiForumPostEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiForumPostEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiForumPostEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 论坛帖子表导入失败：", e);
            throw new CommonException("论坛帖子表导入失败");
        }
    }

    public JSONObject doImport(List<ApiForumPost> allDataList, ApiForumPostEditParam apiForumPostEditParam, int i) {
        String postId = apiForumPostEditParam.getPostId();
        Integer status = apiForumPostEditParam.getStatus();
        if(ObjectUtil.hasEmpty(postId, status)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiForumPost::getPostId).indexOf(apiForumPostEditParam.getPostId());
                ApiForumPost apiForumPost;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiForumPost = new ApiForumPost();
                } else {
                    apiForumPost = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiForumPostEditParam, apiForumPost);
                if(isAdd) {
                    allDataList.add(apiForumPost);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiForumPost);
                }
                this.saveOrUpdate(apiForumPost);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiForumPostIdParam> apiForumPostIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiForumPostEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiForumPostIdParamList)) {
            List<String> postIdList = CollStreamUtil.toList(apiForumPostIdParamList, ApiForumPostIdParam::getPostId);
            dataList = BeanUtil.copyToList(this.listByIds(postIdList), ApiForumPostEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiForumPostEditParam.class);
         }
         String fileName = "论坛帖子表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiForumPostEditParam.class).sheet("论坛帖子表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 论坛帖子表导出失败：", e);
         CommonResponseUtil.renderError(response, "论坛帖子表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
