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
@TableName("finance_user")
public class FinanceUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 工号
     */
    @TableField("work_code")
    private String workCode;

    @TableField("work_name")
    private String workName;

    /**
     * 部门编码
     */
    @TableField("department_code")
    private String departmentCode;

    /**
     * 企业微信部门id
     */
    @TableField("department_qw_code")
    private String departmentQwCode;

    /**
     * 职位名称
     */
    @TableField("position_name")
    private String positionName;

    /**
     * 手机号
     */
    @TableField("user_phone")
    private String userPhone;

    /**
     * 性别
     */
    @TableField("user_sex")
    private String userSex;

    /**
     * 邮箱
     */
    @TableField("user_email")
    private String userEmail;

    /**
     * 删除状态：0正常，1删除
     */
    @TableField("is_del")
    private Integer isDel = 0;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime = new Date();

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;


    public FinanceUser(String workCode, String workName, String departmentCode, String positionName, String userPhone, String userSex, String userEmail) {
        this.workCode = workCode;
        this.workName = workName;
        this.departmentCode = departmentCode;
        this.positionName = positionName;
        this.userPhone = userPhone;
        this.userSex = userSex;
        this.userEmail = userEmail;
    }

    public FinanceUser() {
    }

}
