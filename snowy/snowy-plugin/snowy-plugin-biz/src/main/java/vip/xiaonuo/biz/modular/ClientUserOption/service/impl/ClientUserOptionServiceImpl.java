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
package vip.xiaonuo.biz.modular.ClientUserOption.service.impl;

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
import vip.xiaonuo.biz.modular.ClientUserOption.entity.ClientUserOption;
import vip.xiaonuo.biz.modular.ClientUserOption.mapper.ClientUserOptionMapper;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionAddParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionEditParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionIdParam;
import vip.xiaonuo.biz.modular.ClientUserOption.param.ClientUserOptionPageParam;
import vip.xiaonuo.biz.modular.ClientUserOption.service.ClientUserOptionService;

import vip.xiaonuo.common.util.CommonDownloadUtil;
import vip.xiaonuo.common.util.CommonResponseUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * C端用户Service接口实现类
 *
 * @author yy
 * @date  2025/12/02 16:05
 **/
@Service
public class ClientUserOptionServiceImpl extends ServiceImpl<ClientUserOptionMapper, ClientUserOption> implements ClientUserOptionService {

    @Override
    public Page<ClientUserOption> page(ClientUserOptionPageParam clientUserOptionPageParam) {
        QueryWrapper<ClientUserOption> queryWrapper = new QueryWrapper<ClientUserOption>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(clientUserOptionPageParam.getAccount())) {
            queryWrapper.lambda().like(ClientUserOption::getAccount, clientUserOptionPageParam.getAccount());
        }
        if(ObjectUtil.isNotEmpty(clientUserOptionPageParam.getName())) {
            queryWrapper.lambda().like(ClientUserOption::getName, clientUserOptionPageParam.getName());
        }
        if(ObjectUtil.isNotEmpty(clientUserOptionPageParam.getPhone())) {
            queryWrapper.lambda().like(ClientUserOption::getPhone, clientUserOptionPageParam.getPhone());
        }
        if(ObjectUtil.isAllNotEmpty(clientUserOptionPageParam.getSortField(), clientUserOptionPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(clientUserOptionPageParam.getSortOrder());
            queryWrapper.orderBy(true, clientUserOptionPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(clientUserOptionPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ClientUserOption::getSortCode);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ClientUserOptionAddParam clientUserOptionAddParam) {
        ClientUserOption clientUserOption = BeanUtil.toBean(clientUserOptionAddParam, ClientUserOption.class);
        if(this.count(new LambdaQueryWrapper<ClientUserOption>().eq(ClientUserOption::getAccount, clientUserOption.getAccount())) > 0) {
            throw new CommonException("存在重复的账号，值为：{}", clientUserOption.getAccount());
        }
        this.save(clientUserOption);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ClientUserOptionEditParam clientUserOptionEditParam) {
        ClientUserOption clientUserOption = this.queryEntity(clientUserOptionEditParam.getId());
        BeanUtil.copyProperties(clientUserOptionEditParam, clientUserOption);
        if(this.count(new LambdaQueryWrapper<ClientUserOption>().ne(ClientUserOption::getId, clientUserOption.getId()).eq(ClientUserOption::getAccount, clientUserOption.getAccount())) > 0) {
            throw new CommonException("存在重复的账号，值为：{}", clientUserOption.getAccount());
        }
        this.updateById(clientUserOption);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ClientUserOptionIdParam> clientUserOptionIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(clientUserOptionIdParamList, ClientUserOptionIdParam::getId));
    }

    @Override
    public ClientUserOption detail(ClientUserOptionIdParam clientUserOptionIdParam) {
        return this.queryEntity(clientUserOptionIdParam.getId());
    }

    @Override
    public ClientUserOption queryEntity(String id) {
        ClientUserOption clientUserOption = this.getById(id);
        if(ObjectUtil.isEmpty(clientUserOption)) {
            throw new CommonException("C端用户不存在，id值为：{}", id);
        }
        return clientUserOption;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ClientUserOptionEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "C端用户导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ClientUserOptionEditParam.class).sheet("C端用户").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> C端用户导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "C端用户导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "clientUserOptionImportTemplate.xlsx"));
            // 读取excel
            List<ClientUserOptionEditParam> clientUserOptionEditParamList =  EasyExcel.read(tempFile).head(ClientUserOptionEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ClientUserOption> allDataList = this.list();
            for (int i = 0; i < clientUserOptionEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, clientUserOptionEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", clientUserOptionEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> C端用户导入失败：", e);
            throw new CommonException("C端用户导入失败");
        }
    }

    public JSONObject doImport(List<ClientUserOption> allDataList, ClientUserOptionEditParam clientUserOptionEditParam, int i) {
        String id = clientUserOptionEditParam.getId();
        String account = clientUserOptionEditParam.getAccount();
//        Integer isDeleted = clientUserOptionEditParam.getIsDeleted();
        if(ObjectUtil.hasEmpty(id, account)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ClientUserOption::getId).indexOf(clientUserOptionEditParam.getId());
                ClientUserOption clientUserOption;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    clientUserOption = new ClientUserOption();
                } else {
                    clientUserOption = allDataList.get(index);
                }
                if(isAdd) {
                    boolean repeatAccount = allDataList.stream().anyMatch(tempData -> ObjectUtil
                            .isNotEmpty(tempData.getAccount()) && tempData.getAccount().equals(clientUserOptionEditParam.getAccount()));
                    if(repeatAccount) {
                       return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "新增数据时字段【账号（account）】与数据库中数据重复，值为：" + clientUserOptionEditParam.getAccount());
                    }
                } else {
                    boolean repeatAccount = allDataList.stream().anyMatch(tempData -> ObjectUtil
                            .isNotEmpty(tempData.getAccount()) && tempData.getAccount()
                            .equals(clientUserOptionEditParam.getAccount()) && !tempData.getId().equals(clientUserOption.getId()));
                    if(repeatAccount) {
                       return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "更新数据时字段【账号（account）】与数据库中数据重复，值为：" + clientUserOptionEditParam.getAccount());
                    }
                }
                BeanUtil.copyProperties(clientUserOptionEditParam, clientUserOption);
                if(isAdd) {
                    allDataList.add(clientUserOption);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, clientUserOption);
                }
                this.saveOrUpdate(clientUserOption);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ClientUserOptionIdParam> clientUserOptionIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ClientUserOptionEditParam> dataList;
         if(ObjectUtil.isNotEmpty(clientUserOptionIdParamList)) {
            List<String> idList = CollStreamUtil.toList(clientUserOptionIdParamList, ClientUserOptionIdParam::getId);
            dataList = BeanUtil.copyToList(this.listByIds(idList), ClientUserOptionEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ClientUserOptionEditParam.class);
         }
         String fileName = "C端用户_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ClientUserOptionEditParam.class).sheet("C端用户").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> C端用户导出失败：", e);
         CommonResponseUtil.renderError(response, "C端用户导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
