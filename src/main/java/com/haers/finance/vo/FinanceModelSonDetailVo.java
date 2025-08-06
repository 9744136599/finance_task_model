package com.haers.finance.vo;

import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/23 16:09
 */
@Getter
@Setter
public class FinanceModelSonDetailVo implements Serializable {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 模块id
     */
    private Long modelId;

    /**
     * 编号（取模块编号）
     */
    private String sn;

    private String modelSn;
    private String modelName;

    private String timeNode;


    /**
     * 执行人
     */
    private String managerName;
    /**
     * 负责人
     */
    private String userName;
    private String uploadRequirements;

    private String remark;

    private String actualTime;

    /**
     * 项目状态：0完成，1未完成
     */
    private Integer actualStatus;

    /**
     * 完成类型，0绿灯 1黄灯 2红灯 4灰灯
     */
    private Integer actualType;
    /**
     * 填报要求
     */
    private String fillingRequirements;

    private Integer leve;
    private Integer level;

    public void pageList(String modelSn, String modelName, String timeNode, String userName, String uploadRequirements, String remark,String fillingRequirements,Integer leve) {
        this.modelSn = modelSn;
        this.modelName = modelName;
        this.timeNode = timeNode;
        this.userName = userName;
        this.uploadRequirements = uploadRequirements;
        this.remark = remark;
        this.fillingRequirements=fillingRequirements;
        this.level=leve;
    }

    public FinanceModelSonDetailVo() {
    }
}
