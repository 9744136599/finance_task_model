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
 * 权限表
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_sys_permissions")
public class FinancePermissions implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 权限名称
     */
    @TableField("permissions_name")
    private String permissionsName;

    /**
     * 父id
     */
    @TableField("parent_id")
    private String parentId;

    /**
     * 父编号列表
     */
    @TableField("parent_ids")
    private String parentIds;

    /**
     * 权限
     */
    @TableField("permission")
    private String permission;

    /**
     * 权限类型，1按钮，2菜单
     */
    @TableField("resource_type")
    private Integer resourceType;

    /**
     * is_del
     */
    @TableField("is_del")
    private Integer isDel;

    /**
     * create_time
     */
    @TableField("create_time")
    private Date createTime;

}
