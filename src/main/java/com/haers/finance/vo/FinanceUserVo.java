package com.haers.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description 获取用户
 * @Author Zjt
 * @Date 2025/1/10 15:38
 */
@Data
public class FinanceUserVo implements Serializable {

    //sysUser的id
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 工号
     */
    private String workCode;

    private String workName;

    /**
     * 部门编码
     */
    private String departmentCode;

    private String departmentName;

    private String userPhone;

    private String roleName;

}
