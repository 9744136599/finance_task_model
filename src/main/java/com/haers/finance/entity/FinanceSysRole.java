package com.haers.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 角色表
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_sys_role")
public class FinanceSysRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 角色名称
     */
    @TableField("role_name")
    private String roleName;

    @TableField("is_del")
    private Integer isDel;

    @TableField("create_time")
    private Date createTime;
    /**
     * 角色对应权限集合
     */
    @TableField(exist = false)
    private Set<FinancePermissions> permissions;
}
