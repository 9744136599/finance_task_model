package com.haers.finance.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 1
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("department_view")
public class DepartmentView implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("部门负责人工号")
    private String departmentResponsiblePersonnelNumber;

    @TableField("所属公司")
    private String belongingCompany;

    @TableField("是否生效")
    private Boolean status;

    @TableField("部门编码")
    private String departmentCode;

    @TableField("上级部门编码")
    private String superiorDepartmentCode;

    @TableField("创建日期")
    private Date create_time;

    @TableField("部门负责人姓名")
    private String nameOfDepartmentHead;

    @TableField("所属公司编码")
    private String companyCode;

    @TableField("上级部门")
    private String superiorDepartment;

    @TableField("部门名称")
    private String departmentName;

    @TableField("失效日期")
    private Date expiringDate;


}
