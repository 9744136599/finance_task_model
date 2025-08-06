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
 * 定时任务执行日志表
 * </p>
 *
 * @author Zero
 * @since 2024年12月25日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_task_log")
public class FinanceTaskLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 0推送日，1预警日，2红灯日,3节点日，4定时获取次日需要推送，5定时预警创建  6定时节点创建  7定时拉取集团公司架构  8 定时拉取公司部门  9定时拉取用户
     */
    @TableField("type")
    private Integer type;


    @TableField("method_describe")
    private String methodDescribe;

    /**
     * 执行结果
     */
    @TableField("result")
    private String result;

    @TableField("create_time")
    private Date createTime=new Date();

    @TableField("params")
    private String params;

    public FinanceTaskLog(Integer type, String methodDescribe, String result,String params) {
        this.type = type;
        this.methodDescribe = methodDescribe;
        this.result = result;
        this.params = params;
    }

    public FinanceTaskLog() {
    }
}
