package com.haers.finance.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.haers.finance.entity.FinanceSysRole;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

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
public class FinanceSysUserVo implements Serializable {

    /**
     * id
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 用户名
     */
    private String userName;


    /**
     * 用户名
     */
    private String nickName;

    /**
     * zhiwei
     */
    private String positionName;

    /**
     * 工号
     */
    private String workCode;


    private String roleName;


}
