package com.haers.finance.vo.poiVo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 列表中心导出表格
 * @Author Zjt
 * @Date 2025/1/3 8:58
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FinanceModelDetailPoiVo {
    /**
     * 编号（取模块编号）
     */
    @Excel(name = "项目编号", width = 20)
    private String modelSn;

    @Excel(name = "项目名称", width = 20)
    private String modelName;
    @Excel(name = "级别", width = 6, replace = {"级别1_1", "级别2_2", "级别3_3", "级别4_4"})
    private Integer leve;

    @Excel(name = "填表要求", width = 40)
    private String fillingRequirements;

    @Excel(name = "节点时间", width = 10)
    private String timeNode;

    @Excel(name = "负责人", width = 8)
    private String userName;

    /**
     * 执行人
     */
    @Excel(name = "执行人", width = 15)
    private String managerName;

    @Excel(name = "上报模板", width = 30)
    private String uploadRequirements;

    @Excel(name = "实际完成日", width = 40)
    private String actualTime;
    @Excel(name = "红绿灯", width = 8, replace = {"绿灯_0", "黄灯_1", "红灯_2", "灰灯_4"})
    private Integer actualType;
    @Excel(name = "完成状态", width = 8, replace = {"已按期完成_0", "逾期已完成_1", "逾期未完成_2", "正常进行中_4","全部完成_5"})
    private Integer actualStatus;



}
