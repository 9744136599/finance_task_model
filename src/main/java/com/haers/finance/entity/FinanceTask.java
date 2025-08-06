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
 * @since 2024年12月16日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_task")
public class FinanceTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 动态定时任务时间表
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 定时任务表达式
     */
    @TableField("cron_expression")
    private String cronExpression;

    /**
     * 描述
     */
    @TableField("cron_describe")
    private String cronDescribe;

    /**
     * 要执行的bean名称
     */
    @TableField("bean_name")
    private String beanName;

    /**
     * 方法名称
     */
    @TableField("method_name")
    private String methodName;

    /**
     * 方法参数
     */
    @TableField("method_params")
    private String methodParams;

    /**
     * 删除状态。0正常，1删除
     */
    @TableField("is_del")
    private Integer isDel=0;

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

    public FinanceTask(String cronExpression, String cronDescribe, String beanName, String methodName, String methodParams) {
        this.cronExpression = cronExpression;
        this.cronDescribe = cronDescribe;
        this.beanName = beanName;
        this.methodName = methodName;
        this.methodParams = methodParams;
    }

    public FinanceTask() {
    }
}
