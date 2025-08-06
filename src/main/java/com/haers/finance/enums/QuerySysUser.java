package com.haers.finance.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 账号相关的参数条件
 * @Author Zjt
 * @Date 2025/1/8 13:09
 */
@Data
public class QuerySysUser {
    @ApiModelProperty(value = "第几页", required = false)
    private Integer offset = 0;
    @ApiModelProperty(value = "每页条数", required = false)
    private Integer pageSize = 10;
    @ApiModelProperty(value = "模糊参数", required = false)
    private String param;
    @ApiModelProperty(value = "角色名称", required = false)
    private String roleName;
}
