package com.haers.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@TableName("finance_model_son_detail")
public class FinanceModelSonDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 模块id
     */
    @TableField("model_id")
    private Long modelId;

    /**
     * 编号（取模块编号）
     */
    @TableField("sn")
    private String sn;

    /**
     * 负责人
     */
    @TableField("manager_name")
    private String managerName;

    /**
     * 负责人id
     */
    @TableField("manager_code")
    private String managerCode;

    @TableField("create_time")
    private Date createTime;

    /**
     * 实际完成时间
     */
    @TableField("actual_time")
    private String actualTime;

    /**
     * 完成类型，0绿灯1黄灯2红灯
     */
    @TableField("actual_type")
    private Integer actualType;

    /**
     * 项目状态：0完成，1未完成
     */
    @TableField("actual_status")
    private Integer actualStatus;

    @TableField("update_time")
    private Date updateTime;

    @TableField("commit_text")
    private String commitText;

    @TableField("is_del")
    private Integer isDel = 0;


    /**
     * 上报模板，为查询模块子任务列表添加
     */
    @TableField(exist = false)
    private String fillingRequirements;
    /**
     * 上报模板，为查询模块子任务列表添加
     */
    @TableField(exist = false)
    private String uploadRequirements;

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public void saveCommit(Integer type, String commitText) {
        this.updateTime = new Date();
        this.actualStatus = 0;
        this.actualType = type;
        this.commitText = commitText;
    }

}
