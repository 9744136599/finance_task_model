package com.haers.finance.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class FinanceModelDetailPageVO {

    /**
     * 项目ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 项目编号
     */
    private String sn;

    /**
     * 项目名称
     */
    private String modelName;


    /**
     * 填报要求
     */
    private String fillingRequirements;

    /**
     * 时间节点
     */
    private String timeNode;

    /**
     * 负责人名称
     */
    private String managerName;

    /**
     * 执行人名称多个用，分割
     */
    private String executeNames;

    /**
     * 上报要求
     */
    private String uploadRequirements;

    /**
     * 实际完成时间
     */
    private String actualTime;

    /**
     * 项目状态：0已按期完成，1逾期已完成，2逾期未完成，3逾期未完成，4正常进行中，5全部完成（项目关闭）
     */
    @TableField("actual_status")
    private Integer actualStatus;

    /**
     * 项目状态描述：0已按期完成，1逾期已完成，2逾期未完成，3逾期未完成，4正常进行中，5全部完成（项目关闭）
     */
    @TableField("actual_status")
    private String actualStatusStr;

    /*
    创建时间
     */
    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    /**
     * 级别
     */
    private Integer level;

    /**
     * 红绿灯状态
     */
    private Integer actualType;

}
