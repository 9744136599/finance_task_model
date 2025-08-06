package com.haers.finance.controller;


import cn.hutool.core.date.DateUtil;
import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.entity.FileDetail;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FileDetailMapper;
import com.haers.finance.mapper.FinanceModelDetailMapper;
import com.haers.finance.mapper.FinanceModelSonDetailMapper;
import com.haers.finance.service.*;
import com.haers.finance.utils.Assert;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.QwNoticeBodyUtils;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.easyExcel.EasyExcelUtils;
import com.haers.finance.vo.LoginUserVo;
import com.haers.finance.vo.poiVo.FinanceModelDetailPoiVo;
import com.haers.finance.vo.poiVo.FinanceModelImportVo;
import com.haers.finance.vo.poiVo.FinanceModelSonDetailCountPoiVo;
import com.haers.finance.vo.poiVo.FinanceModelSonDetailPoiVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.*;

/**
 * @Description 基础控制器
 * @Author Zjt
 * @Date 2024/12/12 13:38
 */
@Slf4j
@Api(tags = "财务定时模块-基础类")
@RestController
@RequestMapping("/base")
public class BaseController extends BaseToolV1 {
    private String path = "FinanceFile/";
    @Value("${key.redis.allUser}")
    private String userAllKey;

    @Value("${key.redis.modelSn}")
    private String modelSn;

    @Value("${qywx.AgentId}")
    private String AgentId;

    @Value("${qywx.Secret}")
    private String Secret;

    @Value("${qywx.CorpID}")
    private String CorpID;

    @Value("${key.redis.accessToken}")
    private String qWtoken;
    @Resource
    private RedisUtils redisUtils;
    @Resource
    private FinanceUserService financeUserService;

    @Resource
    private FinanceModelService financeModelService;
    @Resource
    private FinanceModelSonService financeModelSonService;
    @Resource
    private FinanceModelDetailService financeModelDetailService;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;
    @Resource
    private FinanceModelSonDetailMapper financeModelSonDetailMapper;
    @Autowired
    private FileStorageService fileStorageService;
    @Resource
    private FileDetailMapper fileDetailMapper;
    @Resource
    private FinanceModelDetailMapper financeModelDetailMapper;


    @ApiOperation(value = "通用上传", httpMethod = "POST")
    @RequestMapping(value = "/uploadFile", method = RequestMethod.POST)
    public Result<?> uploadFile(MultipartFile file) {
        log.info("------通用文件上传开始------");
        if (file.isEmpty()) {
            log.error("通用文件上传结束，文件为空。");
            return Result.failed(ReturnCode.PARAM_FILE_NULL);
        }
        String time = DateUtil.format(new Date(), "yyyy/MM/dd/");
        FileInfo fileInfo = fileStorageService
                .of(file)
                .setPath(path + time) // 保存到相对路径下，为了方便管理，不需要可以不写
                .setObjectId("0") // 关联对象id，为了方便管理，不需要可以不写
                .setObjectType("0") // 关联对象类型，为了方便管理，不需要可以不写
                .upload(); // 将文件上传到对应地方
        //return fileInfo == null ? "上传失败！" : fileInfo.getUrl();
        if (null == fileInfo) {
            log.error("通用文件上传失败，未上传到指定地方！");
            return Result.failed(ReturnCode.ERROR);
        }
        log.info("------通用文件上传结束------");
        Map<String, String> map = new HashMap<>();
        map.put("id", fileInfo.getId());
        map.put("path", fileInfo.getUrl());
        map.put("fileName", fileInfo.getOriginalFilename());
        return Result.succeed(map);
    }


    @ApiOperation(value = "通用下载", httpMethod = "GET")
    @RequestMapping(value = "/downLoadFile/{id}", method = RequestMethod.GET)
    public Result<?> downLoadFile(HttpServletResponse response, @PathVariable String id) {
        log.info("通用文件下载开始，文件ID:{}", id);
        try {
            FileDetail fileDetail = fileDetailMapper.selectById(id);
            if (null == fileDetail) {
                log.info("通用文件下载结束，未找到该文件ID:{}，相关记录。", id);
                return Result.failed(ReturnCode.PARA_ERROR);
            }
            //下载
            byte[] bytes = fileStorageService.download(fileDetail.getUrl()).bytes();
            response.reset();
            response.setContentType("application/octet-stream");
            response.setContentLength(Math.toIntExact(fileDetail.getSize()));
            response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder
                    .encode(fileDetail.getFilename(), "UTF-8"));
            OutputStream os = response.getOutputStream();
            os.write(bytes);
            os.close();
        } catch (Exception e) {
            log.error("通用文件下载错误文件ID：{}，错误信息：", id, e);
            throw new ParamIsNullException(ReturnCode.PARAM_CON_ERROR.getCode(), ReturnCode.PARAM_CON_ERROR.getValue());
        }
        log.info("通用文件下载结束，文件ID:{}", id);
        return null;
    }


    @ApiOperation(value = "导出指定项目的子任务列表", httpMethod = "GET")
    @RequestMapping(value = "/exportModelSonAppoint", method = RequestMethod.GET)
    public Result<?> selectDetailAndSon(
            String id,
            String executeNames,
            String createTimeStart,
            String createTimeEnd,
            HttpServletResponse response, HttpServletRequest request) {
        log.info("导出指定项目的子任务列表，参数id:{},executeNames{},createTimeStart{},createTimeEnd{}", id, executeNames, createTimeStart, createTimeEnd);
        Assert.isNull(id, "导出指定项目的子任务列表");
        // 创建主任务查询条件,确认主表(FinanceModelDetail)该模块是否存在
        FinanceModelDetail financeModelDetail = financeModelDetailService.getById(id);
        if (null == financeModelDetail) {
            log.info("导出指定项目的子任务列表，未找到符合要求的项目。参数id:{},executeNames{},createTimeStart{},createTimeEnd{}", id, executeNames, createTimeStart, createTimeEnd);
            EasyExcelUtils.exportExcel(null, "编号" + financeModelDetail.getSn() + "子任务", "编号" + financeModelDetail.getSn() + "子任务", FinanceModelSonDetailPoiVo.class, "编号" + financeModelDetail.getSn() + "子任务列表.xls", response);
            return Result.failed(ReturnCode.PARAM_ERROR);
        }
        Query query = new Query();
        query.setStartTime(createTimeStart);
        query.setEndTime(createTimeEnd);
        query.setExecuteNames(executeNames);
        query.setId(id);
        List<FinanceModelSonDetailPoiVo> financeModelSonDetailPoiVo = financeModelSonDetailService.selectDetailAndSon(query, financeModelDetail);
        EasyExcelUtils.exportExcel(financeModelSonDetailPoiVo, "编号" + financeModelDetail.getSn() + "子任务", "编号" + financeModelDetail.getSn() + "子任务", FinanceModelSonDetailPoiVo.class, "编号" + financeModelDetail.getSn() + "子任务列表.xls", response);
        return Result.succeed("完成");
    }


    @ApiOperation(value = "导出汇总子任务列表", httpMethod = "GET")
    @RequestMapping(value = "/exportModelSonList", method = RequestMethod.GET)
    public void exportModelSonList(
            String modelName,
            Integer level,
            String managerName,
            String executeNames,
            String createTimeStart,
            String createTimeEnd,
            String sn,
            String workCode,
            HttpServletResponse response, HttpServletRequest request) {
        log.info("导出汇总子任务列表，参数modelNames:{},level:{},managerNames:{},executeNames:{}," +
                "startTime:{},endTime:{},sn:{}", modelName, level, managerName, executeNames, createTimeStart, createTimeEnd, sn);
        String[] managerNamesCode = null;
        String[] executeNamesCode = null;
        if (null != managerName && 0 < managerName.length()) {
            managerNamesCode = managerName.split(",");
        }
        if (null != executeNames && 0 < executeNames.length()) {
            executeNamesCode = executeNames.split(",");
        }
//        String workCode = getWorkCode(request);
        List<FinanceModelSonDetailCountPoiVo> financeModelSonDetailCountPoiVos = financeModelSonDetailMapper.exportModelSonList(
                modelName, level, managerNamesCode, executeNamesCode, createTimeStart, createTimeEnd, sn, workCode
        );
        if (null == financeModelSonDetailCountPoiVos || 0 >= financeModelSonDetailCountPoiVos.size()) {
            log.info("导出汇总子任务列表-未找到符合要去数据，参数modelNames:{},level:{},managerNames:{},executeNames:{}," +
                    "startTime:{},endTime:{},sn:{}", modelName, level, managerName, executeNames, createTimeStart, createTimeEnd, sn);
        }
        EasyExcelUtils.exportExcel(financeModelSonDetailCountPoiVos, "子任务汇总", "子任务汇总", FinanceModelSonDetailCountPoiVo.class, "子任务汇总列表.xls", response);
    }

    @ApiOperation(value = "导出项目中心列表", httpMethod = "GET")
    @RequestMapping(value = "/exportModelDetailList", method = RequestMethod.GET)
    public void exportModelDetailList(
            String sn,
            Integer level,
            String modelName,
            String managerName,
            String executeNames,
            String createTimeStart,
            String createTimeEnd,
            Integer actualStatus,
            String workCode,
            HttpServletResponse response, HttpServletRequest request) {
        log.info("导出项目中心列表，参数modelNames:{},level:{},managerNames:{},executeNames:{}," +
                        "startTime:{},endTime:{},sn:{},actualStatus{}", modelName, level, managerName, executeNames,
                createTimeStart, createTimeEnd, sn, actualStatus);
        String[] managerNamesCode = null;
        String[] executeNamesCode = null;
        if (null != modelName && 0 >= modelName.length()) {
            modelName = null;
        }
        if (null != managerName && 0 < managerName.length()) {
            managerNamesCode = managerName.split(",");
        }
        if (null != executeNames && 0 < executeNames.length()) {
            executeNamesCode = executeNames.split(",");
        }
//        String workCode = getWorkCode(request);

        List<FinanceModelDetailPoiVo> financeModelDetailPoiVos = financeModelDetailMapper.exportModelDetailListV1(
                modelName, level, managerNamesCode, executeNamesCode, createTimeStart, createTimeEnd, sn, actualStatus, workCode
        );
        if (null == financeModelDetailPoiVos || 0 >= financeModelDetailPoiVos.size()) {
            log.info("导出项目中心列表未找到符合的数据，参数modelNames:{},level:{},managerNames:{},executeNames:{}," +
                            "startTime:{},endTime:{},sn:{},actualStatus{}", modelName, level, managerName, executeNames,
                    createTimeStart, createTimeEnd, sn, actualStatus);
        }
        EasyExcelUtils.exportExcel(financeModelDetailPoiVos, "项目中心列表", "项目中心列表", FinanceModelDetailPoiVo.class, "项目中心列表.xls", response);
    }


    @ApiOperation(value = "导出创建模块化项目模板", httpMethod = "GET")
    @RequestMapping(value = "/downModelExcel", method = RequestMethod.GET)
    public void downModelExcel(
            HttpServletResponse response, HttpServletRequest request) {
        log.info("生成创建模块化项目模板");
        List<FinanceModelImportVo> exampleModelVo = financeModelService.FinanceModelImportList();
//        List<FinanceModelImportVo> exampleModelVo=getExampleList();
        EasyExcelUtils.exportExcel(exampleModelVo, "批量创建模块化项目", "模块化项目", FinanceModelImportVo.class, "模块化项目导入模板.xls", response);
    }

    /**
     * 模板填写说明
     *
     * @return 说明
     */
    private List<FinanceModelImportVo> getExampleList() {
        List<FinanceModelImportVo> list = new ArrayList<>();
        //每日
        FinanceModelImportVo day = new FinanceModelImportVo();
        day.setNum("1");
        day.setModelName("每日频率定时任务示例");
        day.setFrequencyType(2);
        day.setLevel(1);
        day.setFillingRequirements("说明，频率字段填写范围为1-4级，每个级别用数字1、2、3、4代替即可");
        day.setTimeNode("每日频率各时间数据请按照xx点xx分格式填写,如：19点30分");
        day.setPushTimeMonth(1);
        day.setPushTime("是否在本月字段，统一填写是");
        day.setEarlyWarningMonth(1);
        day.setEarlyWarning("18点30分");
        day.setRedWarning("19点31分");
        day.setManagerName("管理人员");
        day.setExecuteNames("执行人员1，执行人员2");
        day.setUploadRequirements("多个执行人员时请用英文状态下的“,”号进行分割");
        day.setRemark("季度频率选择只在频率内容为每季时填写");
        list.add(day);

        //每月
        FinanceModelImportVo month = new FinanceModelImportVo();
        month.setNum("2");
        month.setModelName("每月频率定时任务示例");
        month.setFrequencyType(1);
        month.setLevel(1);
        month.setFillingRequirements("每月频率各时间数据请按照xx日xx点xx分格式填写,如：");
        month.setTimeNode("01日19点30分");
        month.setPushTimeMonth(0);
        month.setPushTime("如需要在上个月推送，是否在本月字段请填写否");
        month.setEarlyWarningMonth(1);
        month.setEarlyWarning("10日18点30分");
        month.setRedWarning("10日19点31分");
        month.setManagerName("管理人员");
        month.setExecuteNames("执行人员1，执行人员2");
        month.setUploadRequirements("多个执行人员时请用英文状态下的“,”号进行分割");
        month.setRemark("季度频率选择只在频率内容为每季时填写");
        list.add(month);

        //每季
        FinanceModelImportVo quarterfin = new FinanceModelImportVo();
        quarterfin.setNum("3");
        quarterfin.setModelName("每季频率定时任务示例");
        quarterfin.setLevel(2);
        quarterfin.setFrequencyType(1);
        quarterfin.setFillingRequirements("说明，频率字段填写范围为1-4级，每个级别用数字1、2、3、4代替即可");
        quarterfin.setTimeNode("每月频率各时间数据请按照xx日xx点xx分格式填写,如：01日19点30分");
        quarterfin.setPushTimeMonth(1);
        quarterfin.setPushTime("如需要在上个月推送，是否在本月字段请填写否");
        quarterfin.setEarlyWarningMonth(1);
        quarterfin.setEarlyWarning("10日18点30分");
        quarterfin.setRedWarning("10日19点31分");
        quarterfin.setManagerName("管理人员");
        quarterfin.setExecuteNames("执行人员1，执行人员2");
        quarterfin.setUploadRequirements("多个执行人员时请用英文状态下的“,”号进行分割");
        quarterfin.setRemark("季度第一个月请输入1，季度第二个月请输入2，季度第三个月请输入3");
        quarterfin.setQuarter(1);
        list.add(quarterfin);

        return list;
    }

//    @ApiOperation(value = "主动触发预警日消息", httpMethod = "POST")
//    @RequestMapping(value = "/ces", method = RequestMethod.POST)
//    public Result<?> ces(@RequestParam String param) {
//        List<FinanceModelDetail> financeModelDetails = financeModelDetailService.list(
//                new QueryWrapper<FinanceModelDetail>()
//                        .eq("finance_mode_id", param)
//                        .ne("actual_status", 5)
//                        .ne("actual_status", 0)
//        );
//        if (null == financeModelDetails || 0 >= financeModelDetails.size()) {
//            log.info("未找到{}该项目下符合要求的项目。", param);
//            return null;
//        }
//        List<Long> ids = financeModelDetails.stream().map(FinanceModelDetail::getId).collect(Collectors.toList());
//        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailService.list(
//                new QueryWrapper<FinanceModelSonDetail>().in("model_id", ids)
//
//        );
//        //检查节点状态
//        List<String> userCode = new ArrayList<>();
//        for (FinanceModelDetail financeModelDetail : financeModelDetails) {
//            int i = 0;
//            for (FinanceModelSonDetail financeModelSonDetail : financeModelSonDetails) {
//                if (financeModelDetail.getId().equals(financeModelSonDetail.getModelId())) {
//                    if (financeModelSonDetail.getActualStatus() != 0) {
//                        i = 1;
//                        financeModelSonDetail.setActualType(1);
//                        financeModelSonDetail.setUpdateTime(new Date());
//                        userCode.add(financeModelSonDetail.getManagerCode());
//                    }
//                }
//            }
//            if (i != 0) {
//                userCode.add(financeModelDetail.getManagerCode());
//                financeModelDetail.setActualType(1);
//            } else {
//                financeModelDetail.setActualType(0);
//                financeModelDetail.setActualStatus(0);
//            }
//            financeModelDetail.setUpdateTime(new Date());
//        }
//        //批量更新状态
//        financeModelDetailService.saveOrUpdateBatch(financeModelDetails);
//        financeModelSonDetailService.saveOrUpdateBatch(financeModelSonDetails);
//        log.info("需要提醒的code{}", userCode);
//        return Result.succeed(userCode);
//    }


    @ApiOperation(value = "企业微信主动发送通知", httpMethod = "POST")
    @RequestMapping(value = "/activeNotification", method = RequestMethod.POST)
    public Result<?> activeNotification(@RequestParam("id") String id) {
        log.info("企业微信主动发送通知，参数：{}", id);
        FinanceModelSonDetail financeModelSonDetail = financeModelSonDetailService.getById(id);
        if (null == financeModelSonDetail) {
            log.error("企业微信主动发送通知查找当前任务执行人失败。参数：{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        String accessToken = getAccessToken();
        if (null == accessToken || 0 >= accessToken.length()) {
            log.error("获取Token失败，无法推送通知。参数：{}", id);
            return Result.failed(ReturnCode.ACCESS_TOKEN_ERROR);
        }
        String body = QwNoticeBodyUtils.proactivelyRemind(financeModelSonDetail.getManagerCode(), AgentId, financeModelSonDetail.getSn());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        return Result.succeed(ReturnCode.SUCCESS);
    }

//    /**
//     * @param accessToken 访问凭证
//     * @param codeList       通知对象
//     * @param type        通知类型
//     */
//    private void getPushNotice(String accessToken, List<String> codeList, Integer type) {
//        Map<String,Object> map=new HashMap<>();
//        codeList.add("2203454");
////        codeList.add("2104123");
////        codeList.add("1711960");
////        codeList.add("2204107");
//
//        map.put("touser",String.join("|", codeList));
//        map.put("msgtype","textcard");
//        map.put("agentid",AgentId);
//        Map<String,Object> mapContent=new HashMap<>();
//        mapContent.put("title","预警通知");
//        mapContent.put("description","<div class=\\\"gray\\\">"+DateUtil.format(new Date(),"yyyy-MM-dd HH:mm")+"</div> " +
//                "<div class=\\\"normal\\\">你所负责的项目/执行已经到了预警日期，请尽快处理！</div>");
//        mapContent.put("url","www.baidu.com");
//        mapContent.put("btntxt","明细");
//        map.put("textcard",mapContent);
//        map.put("safe","1");
//
//        String json=JSONUtil.toJsonStr(map);
//        System.out.println(json);
//        FinanceTaskUtils.getPushNotice(accessToken,json,null);
//    }

    private String getAccessToken() {
        String accessToken = null;
        if (redisUtils.hasKey(qWtoken)) {
            accessToken = (String) redisUtils.get(qWtoken);
        } else {
            accessToken = FinanceTaskUtils.getAccessToken(CorpID, Secret);
            redisUtils.set(qWtoken, accessToken, 7199);
        }
        return accessToken;
    }

    /**
     * 获取当前登陆人工号
     *
     * @param request
     * @return 工号
     */
    private String getWorkCode(HttpServletRequest request) {
        LoginUserVo loginUserVo = financeSysUser(request);
        if (2 == Integer.valueOf(loginUserVo.getRoles().get(0).getRoleId())) {
            return loginUserVo.getUserName();
        }
        return null;
    }

}
