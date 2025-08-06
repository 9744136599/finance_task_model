package com.haers.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import io.swagger.annotations.ApiModelProperty;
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
@TableName("finance_model")
public class FinanceModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 模块名称
     */
    @TableField("model_name")
    private String modelName;

    /**
     * 填报要求
     */
    @TableField("filling_requirements")
    private String fillingRequirements;

    /**
     * 频率：0每月，1每季，2每日
     */
    @TableField("frequency_type")
    private Integer frequencyType;

    /**
     * 时间节点
     */
    @TableField("time_node")
    private String timeNode;

    /**
     * 推送日
     */
    @TableField("push_time")
    private String pushTime;

    @TableField("push_time_month")
    private Integer pushTimeMonth=1;
    /**
     * 预警时间
     */
    @TableField("early_warning")
    private String earlyWarning;

    @TableField("early_warning_month")
    private Integer earlyWarningMonth=1;
    /**
     * 红灯时间
     */
    @TableField("red_warning")
    private String redWarning;

    /**
     * 负责人名字
     */
    @TableField("manager_name")
    private String managerName;

    /**
     * 负责人ID
     */
    @TableField("manager_code")
    private String managerCode;

    /**
     * 上传要求
     */
    @TableField("upload_requirements")
    private String uploadRequirements;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 邮件通知状态，0启用，1，关闭
     */
    @TableField("email_type")
    private Integer emailType;

    /**
     * 该模块状态，0正常，1关闭
     */
    @TableField("status")
    private Integer status;

    /**
     * 执行人姓名
     */
    @TableField("execute_names")
    private String executeNames;

    @TableField("create_time")
    private Date createTime = new Date();

    @TableField("update_time")
    private Date updateTime;

    /**
     * 删除标记：0正常，1删除
     */
    @TableField("is_del")
    private Integer isDel = 0;

    /**
     * 1：季度1
     * 2：季度2
     * 3：季度3。
     * 只有当频率为季度的时候
     */
    @TableField("quarter")
    private Integer quarter=0;

    /**
     * 级别
     */
    @TableField("level")
    private Integer level;

//
//    @TableField("file_upload")
//    private String fileUpload;
}
