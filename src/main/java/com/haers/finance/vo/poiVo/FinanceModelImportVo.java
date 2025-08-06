package com.haers.finance.vo.poiVo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @Description 批量创建模块化 模板
 * @Author Zjt
 * @Date 2025/2/10 13:39
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FinanceModelImportVo {
    /**
     * 模块名称
     */
    @Excel(name = "序号", width = 20)
    private String num;

    /**
     * 模块化ID
     */
    @Excel(name = "任务sn号（请勿修改）", width = 20)
    private Long id;

    /**
     * 模块名称
     */
    @Excel(name = "模块化名称", width = 20)
    private String modelName;

    /**
     * 填报要求
     */
    @Excel(name = "级别", width = 20)
    private Integer level;;

    @Excel(name = "填报要求", width = 20)
    private String fillingRequirements;

    @Excel(name = "频率", width = 10,replace = {"每月_0", "每季_1","每日_2"})
    private Integer frequencyType;

    @Excel(name = "时间节点", width = 10)
    private String timeNode;
    @Excel(name = "推送日是否在本月(是/否)", width = 15, replace = {"是_1", "否_0", "无用_-1"})
    private Integer pushTimeMonth;
    @Excel(name = "推送日", width = 10)
    private String pushTime;

    @Excel(name = "预警日是否在本月(是/否)", width = 15, replace = {"是_1", "否_0", "无用_-1"})
    private Integer earlyWarningMonth;

    @Excel(name = "预警日", width = 10)
    private String earlyWarning;



    @Excel(name = "红灯日", width = 10)
    private String redWarning;

    @Excel(name = "负责人工号", width = 10)
    private String managerName;

    @Excel(name = "执行人工号（多个工号之间请用英文输入法下的逗号分割）", width = 30)
    private String executeNames;

    @Excel(name = "上报模板", width = 50)
    private String uploadRequirements;

    @Excel(name = "备注", width = 50)
    private String remark;


    /**
     * 1：季度1
     * 2：季度2
     * 3：季度3。
     * 只有当频率为季度的时候
     */
    @Excel(name = "季度频率选择，如频率不为季度该项可不填写（请用数字1、2、3来表示季度第一个月、第二个月）", width = 60)
    private Integer quarter;


}
