package com.haers.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_department")
public class FinanceDepartment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 部门编码
     */
    @TableField("department_code")
    private String departmentCode;

    /**
     * 部门名称
     */
    @TableField("department_name")
    private String departmentName;

    /**
     * 企业微信内的部门id
     */
    @TableField("qw_department_id")
    private String qwDepartmentId;

    @TableField("create_time")
    private Date createTime=new Date();

    @TableField("update_time")
    private Date updateTime;

    /**
     * 上级部门编码
     */
    @TableField("department_parent_code")
    private String departmentParentCode;


    /**
     * 删除状态
     */
    @TableField("is_del")
    private Integer isDel=0;

    /**
     * 所属公司code
     */
    @TableField("company_code")
    private String companyCode;


    public FinanceDepartment(String departmentCode, String departmentName, String departmentParentCode,String companyCode) {
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.departmentParentCode = departmentParentCode;
        this.companyCode = companyCode;
    }

    public FinanceDepartment() {
    }
}
