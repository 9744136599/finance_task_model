package com.haers.finance.vo.poiVo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/27 15:24
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FinanceModelSonDetailCountPoiVo {
    /**
     * 编号（取模块编号）
     */
    @Excel(name = "子任务编号", width = 20)
    private String sn;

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
    @Excel(name = "执行人", width = 8)
    private String managerName;
    /**
     * 负责人
     */
    @Excel(name = "上报模板", width = 40)
    private String uploadRequirements;
    @Excel(name = "备注", width = 40)
    private String remark;

    @Excel(name = "实际完成日", width = 40)
    private String actualTime;
    @Excel(name = "红绿灯", width = 8, replace = {"绿灯_0", "黄灯_1", "红灯_2", "灰灯_4"})
    private Integer actualType;


}
