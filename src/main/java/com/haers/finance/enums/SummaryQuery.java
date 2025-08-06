package com.haers.finance.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 汇总查询的json体
 */
@Data
public class SummaryQuery {

    @ApiModelProperty(value = "创建日期开始", required = false)
    private String startTime;
    @ApiModelProperty(value = "创建日期结束", required = false)
    private String endTime;
    @ApiModelProperty(value = "负责人名称", required = false)
    private String managerName;
    @ApiModelProperty(value = "执行人名称", required = false)
    private String executeNames;

    private String[] executeCodes;
    private String[] managerCodes;

    private String workCode;
}
