package com.haers.finance.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 * @date 2023/6/21$ 14:28$
 * @description
 * @see
 * @since
 */
@Data
public class Query {
    @ApiModelProperty(value = "第几页", required = false)
    private Integer offset = 0;
    @ApiModelProperty(value = "每页条数", required = false)
    private Integer pageSize = 10;
    @ApiModelProperty(value = "项目编号", required = false)
    private String sn;
    @ApiModelProperty(value = "优先级别", required = false)
    private String level;
    @ApiModelProperty(value = "模块名称", required = false)
    private String modelName;
    @ApiModelProperty(value = "模块编号", required = false)
    private String modelSn;
    @ApiModelProperty(value = "负责人名称", required = false)
    private String managerName;
    @ApiModelProperty(value = "执行人名称", required = false)
    private String executeNames;
    @ApiModelProperty(value = "创建日期开始", required = false)
    private String startTime;
    @ApiModelProperty(value = "创建日期结束", required = false)
    private String endTime;
    @ApiModelProperty(value = "项目状态", required = false)
    private String actualStatus;
    @ApiModelProperty(value = "频率", required = false)
    private Integer frequencyType;
    @ApiModelProperty(value = "项目ID", required = false)
    private String id;

    @ApiModelProperty(value = "当前登陆人code，不作为交互参数", required = false)
    private String workCode;
    private String[] executeName;
    private String[] managerNamesCode;
    private String actualClose;

}
