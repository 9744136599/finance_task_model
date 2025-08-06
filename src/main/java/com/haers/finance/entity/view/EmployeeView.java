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
 * 3
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("employee_view")
public class EmployeeView implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("姓名")
    private String name;

    @TableField("工号")
    private String code;

    @TableField("电话")
    private String phone;


    @TableField("邮箱")
    private String email;


    @TableField("部门编码")
    private String departmentCode;

    @TableField("性别")
    private String sex;

    @TableField("职位")
    private String position;

}
