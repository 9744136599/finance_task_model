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
@TableName("finance_model_detail")
public class FinanceModelDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属模块名称
     */
    @TableField("finance_mode_id")
    private Long financeModeId;

    /**
     * 项目编号
     */
    @TableField("sn")
    private String sn;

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
     * 负责人名称
     */
    @TableField("manager_name")
    private String managerName;

    /**
     * 负责人名称
     */
    @TableField("manager_code")
    private String managerCode;
    /**
     * 时间节点
     */
    @TableField("time_node")
    private String timeNode;

    /**
     * 执行人名称多个用，分割
     */
    @TableField("execute_names")
    private String executeNames;

    /**
     * 上报要求
     */
    @TableField("upload_requirements")
    private String uploadRequirements;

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
     * 项目状态：0已按期完成，1逾期已完成，2逾期未完成，3逾期未完成，4正常进行中，5全部完成（项目关闭）
     */
    @TableField("actual_status")
    private Integer actualStatus;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;


    @TableField("active_close")
    private Integer activeClose=0;

    @TableField("time_node_num")
    private Long timeNodeNum=System.currentTimeMillis();

    @TableField("remark")
    private String remark;

    /**
     * 红灯日
     */
    @TableField("red_warn")
    private Date redWarn;

    /**
     * 预警日
     */
    @TableField("early_warning")
    private Date earlyWarning;
    /**
     * 时间节点
     */
    @TableField("node_time")
    private Date nodeTime;

    @TableField("level")
    private Integer level;

    @TableField("is_del")
    private Integer isDel=0;

//    @TableField("file_upload")
//    private String fileUpload;

    /**
     * 打印对象内容
     * @return
     */
    @Override
    public String toString() {
        return "FinanceModelDetail{" +
                "id=" + id +
                ", financeModeId=" + financeModeId +
                ", sn='" + sn + '\'' +
                ", modelName='" + modelName + '\'' +
                ", fillingRequirements='" + fillingRequirements + '\'' +
                ", managerName='" + managerName + '\'' +
                ", managerCode='" + managerCode + '\'' +
                ", timeNode='" + timeNode + '\'' +
                ", executeNames='" + executeNames + '\'' +
                ", uploadRequirements='" + uploadRequirements + '\'' +
                ", actualTime='" + actualTime + '\'' +
                ", actualType=" + actualType +
                ", actualStatus=" + actualStatus +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
