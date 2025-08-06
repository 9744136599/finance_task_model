package com.haers.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户与角色对应关系
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_sys_user_role")
public class FinanceSysUserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 角色ID
     */
    @TableField("role_id")
    private Long roleId;

    @TableField("is_del")
    private Integer isDel = 0;

    @TableField("work_code")
    private String workCode;

    public FinanceSysUserRole(Long userId, Long roleId, String workCode) {
        this.userId = userId;
        this.roleId = roleId;
        this.workCode = workCode;
    }

    public FinanceSysUserRole() {
    }
}
