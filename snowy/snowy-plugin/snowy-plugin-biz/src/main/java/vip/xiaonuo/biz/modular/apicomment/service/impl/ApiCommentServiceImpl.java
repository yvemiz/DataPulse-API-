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
package vip.xiaonuo.biz.modular.apicomment.service.impl;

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
import vip.xiaonuo.biz.modular.apicomment.entity.ApiComment;
import vip.xiaonuo.biz.modular.apicomment.mapper.ApiCommentMapper;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentAddParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentEditParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentIdParam;
import vip.xiaonuo.biz.modular.apicomment.param.ApiCommentPageParam;
import vip.xiaonuo.biz.modular.apicomment.service.ApiCommentService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * API评论表Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 10:14
 **/
@Service
public class ApiCommentServiceImpl extends ServiceImpl<ApiCommentMapper, ApiComment> implements ApiCommentService {

    @Override
    public Page<ApiComment> page(ApiCommentPageParam apiCommentPageParam) {
        QueryWrapper<ApiComment> queryWrapper = new QueryWrapper<ApiComment>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(apiCommentPageParam.getApiId())) {
            queryWrapper.lambda().like(ApiComment::getApiId, apiCommentPageParam.getApiId());
        }
        if(ObjectUtil.isNotEmpty(apiCommentPageParam.getUserId())) {
            queryWrapper.lambda().like(ApiComment::getUserId, apiCommentPageParam.getUserId());
        }
        if(ObjectUtil.isNotEmpty(apiCommentPageParam.getStatus())) {
            queryWrapper.lambda().eq(ApiComment::getStatus, apiCommentPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(apiCommentPageParam.getSortField(), apiCommentPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(apiCommentPageParam.getSortOrder());
            queryWrapper.orderBy(true, apiCommentPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(apiCommentPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ApiComment::getCommentId);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApiCommentAddParam apiCommentAddParam) {
        ApiComment apiComment = BeanUtil.toBean(apiCommentAddParam, ApiComment.class);
        this.save(apiComment);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ApiCommentEditParam apiCommentEditParam) {
        ApiComment apiComment = this.queryEntity(apiCommentEditParam.getCommentId());
        BeanUtil.copyProperties(apiCommentEditParam, apiComment);
        this.updateById(apiComment);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ApiCommentIdParam> apiCommentIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(apiCommentIdParamList, ApiCommentIdParam::getCommentId));
    }

    @Override
    public ApiComment detail(ApiCommentIdParam apiCommentIdParam) {
        return this.queryEntity(apiCommentIdParam.getCommentId());
    }

    @Override
    public ApiComment queryEntity(String commentId) {
        ApiComment apiComment = this.getById(commentId);
        if(ObjectUtil.isEmpty(apiComment)) {
            throw new CommonException("API评论表不存在，commentId值为：{}", commentId);
        }
        return apiComment;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCommentEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "API评论表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCommentEditParam.class).sheet("API评论表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API评论表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "API评论表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "apiCommentImportTemplate.xlsx"));
            // 读取excel
            List<ApiCommentEditParam> apiCommentEditParamList =  EasyExcel.read(tempFile).head(ApiCommentEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ApiComment> allDataList = this.list();
            for (int i = 0; i < apiCommentEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, apiCommentEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", apiCommentEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> API评论表导入失败：", e);
            throw new CommonException("API评论表导入失败");
        }
    }

    public JSONObject doImport(List<ApiComment> allDataList, ApiCommentEditParam apiCommentEditParam, int i) {
        String commentId = apiCommentEditParam.getCommentId();
        if(ObjectUtil.hasEmpty(commentId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ApiComment::getCommentId).indexOf(apiCommentEditParam.getCommentId());
                ApiComment apiComment;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    apiComment = new ApiComment();
                } else {
                    apiComment = allDataList.get(index);
                }
                BeanUtil.copyProperties(apiCommentEditParam, apiComment);
                if(isAdd) {
                    allDataList.add(apiComment);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, apiComment);
                }
                this.saveOrUpdate(apiComment);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ApiCommentIdParam> apiCommentIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ApiCommentEditParam> dataList;
         if(ObjectUtil.isNotEmpty(apiCommentIdParamList)) {
            List<String> commentIdList = CollStreamUtil.toList(apiCommentIdParamList, ApiCommentIdParam::getCommentId);
            dataList = BeanUtil.copyToList(this.listByIds(commentIdList), ApiCommentEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ApiCommentEditParam.class);
         }
         String fileName = "API评论表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ApiCommentEditParam.class).sheet("API评论表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> API评论表导出失败：", e);
         CommonResponseUtil.renderError(response, "API评论表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
