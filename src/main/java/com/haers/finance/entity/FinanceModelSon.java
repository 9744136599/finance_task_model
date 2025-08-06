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
@TableName("finance_model_son")
public class FinanceModelSon implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 模块id
     */
    @TableField("model_id")
    private Long modelId;

    /**
     * 编号
     */
    @TableField("code")
    private String code;

    /**
     * 负责人
     */
    @TableField("manager_name")
    private String managerName;

    /**
     * 负责人用户code
     */
    @TableField("manager_code")
    private String managerCode;

    @TableField("create_time")
    private Date createTime=new Date();


    @TableField("is_del")
    private Integer isDel=0;
}
