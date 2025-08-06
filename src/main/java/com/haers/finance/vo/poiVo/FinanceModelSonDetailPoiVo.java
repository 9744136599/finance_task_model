package com.haers.finance.vo.poiVo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 子任务列表导出实体
 * @Author Zjt
 * @Date 2024/12/27 13:44
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FinanceModelSonDetailPoiVo {
    @Excel(name = "子任务编号", width = 20)
    private String sn;
    @Excel(name = "执行人", width = 10)
    private String managerName;
    @Excel(name = "上报模板", width = 30)
    private String fillingRequirements;
    @Excel(name = "完成时间", width = 10)
    private String actualTime;
    //0绿灯1黄灯2红灯4灰灯
    @Excel(name = "红绿灯", width = 8, replace = {"绿灯_0", "黄灯_1", "红灯_2", "灰灯_4"})
    private Integer actualType;
}
