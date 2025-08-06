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
 * 用户表
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_sys_user")
public class FinanceSysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 用户名
     */
    @TableField("nick_name")
    private String nickName;

    /**
     * zhiwei
     */
    @TableField("position_name")
    private String positionName;

    /**
     * 工号
     */
    @TableField("work_coke")
    private String workCoke;

    /**
     * 密码
     */
    @TableField("is_del")
    private Integer isDel=0;

    @TableField("create_time")
    private Date createTime=new Date();

    /**
     * 用户对应的角色集合
     */
    @TableField(exist = false)
    private Set<FinanceSysRole> roles;


    public FinanceSysUser(String userName, String password, String nickName, String positionName, String workCoke) {
        this.userName = userName;
        this.password = password;
        this.nickName = nickName;
        this.positionName = positionName;
        this.workCoke = workCoke;
    }

    public FinanceSysUser() {
    }
}
