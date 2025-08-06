package com.haers.finance.controller;


import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.dto.FinanceModelDto;
import com.haers.finance.entity.FinanceModel;
import com.haers.finance.entity.FinanceModelFile;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.service.FinanceModelFileService;
import com.haers.finance.service.FinanceModelService;
import com.haers.finance.utils.Assert;
import com.haers.finance.utils.easyExcel.EasyExcelUtils;
import com.haers.finance.vo.LoginUserVo;
import com.haers.finance.vo.poiVo.FinanceModelImportVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Slf4j
@Api(tags = "财务定时模块-模块化管理")
@RestController
@RequestMapping("/financeModel")
public class FinanceModelController extends BaseToolV1 {
    @Resource
    private FinanceModelService financeModelService;
    @Resource
    private FinanceModelFileService financeModelFileService;

    @ApiOperation(value = "创建模块化定时任务", httpMethod = "POST")
    @RequestMapping(value = "/createModel", method = RequestMethod.POST)
    public Result<?> createModel(@RequestBody FinanceModelDto financeModelDto) {
        log.info("创建模块化定时任务开始执行---入参{}", financeModelDto.toString());
        if (2 != financeModelDto.getFrequencyType()) {
            //预警与节点
            Boolean flag = thisMonth(financeModelDto.getEarlyWarningMonth(), 1, "预警与节点");
            if (flag) {
                dayHourComparison(financeModelDto.getEarlyWarning(), financeModelDto.getTimeNode(), "预警与节点");
            }
            //推送与预警
            Boolean flagWP = thisMonth(financeModelDto.getPushTimeMonth(), financeModelDto.getEarlyWarningMonth(), "推送与预警");
            if (flagWP) {
                dayHourComparison(financeModelDto.getPushTime(), financeModelDto.getEarlyWarning(), "推送与预警");
            }
        }
        if (2 == financeModelDto.getFrequencyType()) {
            timeComparison(financeModelDto.getEarlyWarning(), financeModelDto.getTimeNode(), "预警与节点");
            timeComparison(financeModelDto.getPushTime(), financeModelDto.getEarlyWarning(), "推送与预警");
        }
        if (0 == financeModelDto.getFrequencyType()) {
            financeModelDto.setQuarter(-1);
        }
        if (2 == financeModelDto.getFrequencyType()) {
            financeModelDto.setQuarter(-1);
            financeModelDto.setEarlyWarningMonth(-1);
            financeModelDto.setPushTimeMonth(-1);
        }
        return financeModelService.createModel(financeModelDto, getUser());
    }


    @ApiOperation(value = "分页获取模块化表格列表", httpMethod = "POST")
    @RequestMapping(value = "/getAllModel", method = RequestMethod.POST)
    public Result<?> getAllModel(@RequestBody Query query, HttpServletRequest request) {
        log.info("分页获取模块化表格列表开始执行-");
        query.setWorkCode(getWorkCode(request));
        return financeModelService.getAllModelPage(query);
    }

    @ApiOperation(value = "更改模块化定时任务", httpMethod = "POST")
    @RequestMapping(value = "/updateModel", method = RequestMethod.POST)
    public Result<?> updateModel(@RequestBody FinanceModelDto financeModelDto) {
        log.info("更改模块化定时任务开始执行---入参{}", financeModelDto.toString());
        return financeModelService.updateModel(financeModelDto, getUser());
    }


    @ApiOperation(value = "删除模块化定时任务", httpMethod = "POST")
    @RequestMapping(value = "/delModel", method = RequestMethod.POST)
    public Result<?> delModel(@RequestParam("id") String id) {
        log.info("删除模块化定时任务开始执行---入参{}", id);
        return financeModelService.delModel(id);
    }

    @ApiOperation(value = "开关邮件", httpMethod = "POST")
    @RequestMapping(value = "/switchEmail", method = RequestMethod.POST)
    public Result<?> switchEmail(@RequestParam("id") String id, @RequestParam("type") String type) {
        log.info("模块化定时任务开关邮件---入参{}，{}", id, type);
        Assert.isNull(id, "开关邮件");
        Assert.isNull(type, "开关邮件");
        return financeModelService.switchEmail(id, type);
    }

    @ApiOperation(value = "开关启用", httpMethod = "POST")
    @RequestMapping(value = "/switchType", method = RequestMethod.POST)
    public Result<?> switchType(@RequestParam("id") String id, @RequestParam("type") String type) {
        log.info("模块化定时任务开关启用---入参{}，{}", id, type);
        Assert.isNull(id, "开关启用");
        Assert.isNull(type, "开关启用");
        return financeModelService.switchType(id, type);
    }

    @ApiOperation(value = "批量导入模块化模板支持新增、修改", httpMethod = "POST")
    @RequestMapping(value = "/importModelExcel", method = RequestMethod.POST)
    public Result<?> importModelExcel(@RequestPart("file") MultipartFile file) {
        log.info("批量导入模块化模板支持新增、修改------start");
        if (null == file) {
            log.error("批量导入模块化模板支持新增、修改{file为null}------end");
            return Result.failed(ReturnCode.PARA_NULL);
        }
        List<FinanceModelImportVo> financeModelImportVos = EasyExcelUtils.importExcel(file, 0, 2, FinanceModelImportVo.class);
        //时间格式校验
        for (FinanceModelImportVo fmiv : financeModelImportVos) {
            log.info("批量导入模块化模板支持新增、修改------验证模板中数据时间格式是否正确");
            if (2 != fmiv.getFrequencyType()) {
                //预警与节点
                Boolean flag = thisMonth(fmiv.getEarlyWarningMonth(), 1, "预警与节点");
                if (flag) {
                    dayHourComparison(fmiv.getEarlyWarning(), fmiv.getTimeNode(), "预警与节点");
                }
                //推送与预警
                Boolean flagWP = thisMonth(fmiv.getPushTimeMonth(), fmiv.getEarlyWarningMonth(), "推送与预警");
                if (flagWP) {
                    dayHourComparison(fmiv.getPushTime(), fmiv.getEarlyWarning(), "推送与预警");
                }
            }
            if (2 == fmiv.getFrequencyType()) {
                timeComparison(fmiv.getEarlyWarning(), fmiv.getTimeNode(), "预警与节点");
                timeComparison(fmiv.getPushTime(), fmiv.getEarlyWarning(), "推送与预警");
            }
        }
        return financeModelService.batchModel(financeModelImportVos);
    }

    @ApiOperation(value = "获取模块化附件列表", httpMethod = "GET")
    @RequestMapping(value = "/getFileList", method = RequestMethod.GET)
    public Result<?> switchType(@RequestParam("id") String id) {
        log.info("获取模块化附件列表---入参{}", id);
        Assert.isNull(id, "获取模块化附件列表");
        return financeModelFileService.getFileList(id);
    }


    /**
     * 判断次本月
     *
     * @param paramOne 1
     * @param paramTwo 2
     * @param msg      方法名
     */
    private boolean thisMonth(Integer paramOne, Integer paramTwo, String msg) {
        if (null == paramOne) {
            log.info("创建模块化次时间节点校验：paramOne参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        if (null == paramTwo) {
            log.info("创建模块化次时间节点校验：paramTwo参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        if (paramOne > paramTwo) {
            log.info("创建模块化次本月校验{}，时间1大于时间2", msg);
            throw new ParamIsNullException(0, ReturnCode.PARA_ERROR.getValue());
        }
        if (paramOne == paramTwo) {
            return true;
        }
        return false;
    }

    /**
     * 日时分比较
     *
     * @param paramOne 1
     * @param paramTwo 2
     */
    private void dayHourComparison(String paramOne, String paramTwo, String msg) {
        if (null == paramOne || 0 >= paramOne.length()) {
            log.info("创建模块化次时间节点校验：paramOne参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        if (null == paramTwo || 0 >= paramTwo.length()) {
            log.info("创建模块化次时间节点校验：paramTwo参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d日HH:mm");
        // 解析字符串为LocalDateTime对象
//        LocalDateTime ldt1 = LocalDateTime.parse(paramOne, formatter);
//        LocalDateTime ldt2 = LocalDateTime.parse(paramTwo, formatter);
        LocalDateTime dateTime1 = LocalDateTime.of(
                LocalDate.now().getYear(),
                LocalDate.now().getMonth(),
                Integer.parseInt(paramOne.replace(" ", "").split("日")[0]),
                Integer.parseInt(paramOne.replace(" ", "").split("日")[1].split(":")[0]),
                Integer.parseInt(paramOne.replace(" ", "").split("日")[1].split(":")[1])
        );
        LocalDateTime dateTime2 = LocalDateTime.of(
                LocalDate.now().getYear(),
                LocalDate.now().getMonth(),
                Integer.parseInt(paramTwo.replace(" ", "").split("日")[0]),
                Integer.parseInt(paramTwo.replace(" ", "").split("日")[1].split(":")[0]),
                Integer.parseInt(paramTwo.replace(" ", "").split("日")[1].split(":")[1])
        );
        //int comparisonResult = ldt1.compareTo(ldt2);
        if (dateTime1.isBefore(dateTime2)) {
            log.info("创建模块化次时间节点校验：{}，正确", msg);
        } else if (dateTime1.isAfter(dateTime2)) {
            log.info("创建模块化次时间节点校验：{}，参数1在参数2之后", msg);
            throw new ParamIsNullException(ReturnCode.PARA_ERROR.getCode(), msg + "时间错误");
        } else {
            log.info("创建模块化次时间节点校验：{}，参数1和参数2参数相等", msg);
            throw new ParamIsNullException(ReturnCode.PARA_ERROR.getCode(), msg + "时间不应相等");
        }
    }

    /**
     * 时分比较
     *
     * @param paramOne 1
     * @param paramTwo 2
     */
    private void timeComparison(String paramOne, String paramTwo, String msg) {
        if (null == paramOne || 0 >= paramOne.length()) {
            log.info("创建模块化次时间节点校验：paramOne参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        if (null == paramTwo || 0 >= paramTwo.length()) {
            log.info("创建模块化次时间节点校验：paramTwo参数为null");
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
        LocalTime localTime1 = LocalTime.parse(paramOne);
        LocalTime localTime2 = LocalTime.parse(paramTwo);
        int comparisonResult = localTime1.compareTo(localTime2);
        if (comparisonResult < 0) {
            log.info("创建模块化次时间节点校验：{}，正确", msg);
        } else if (comparisonResult > 0) {
            log.info("创建模块化次时间节点校验：{}，参数1在参数2之后", msg);
            throw new ParamIsNullException(ReturnCode.PARA_ERROR.getCode(), msg + "时间错误");
        } else {
            log.info("创建模块化次时间节点校验：{}，参数1和参数2参数相等", msg);
            throw new ParamIsNullException(ReturnCode.PARA_ERROR.getCode(), msg + "时间不应相等");
        }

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

