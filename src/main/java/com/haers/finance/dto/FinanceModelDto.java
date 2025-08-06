package com.haers.finance.dto;

import com.haers.finance.vo.UploadVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @Description 财务模块化管理入参
 * @Author Zjt
 * @Date 2024/12/16 16:01
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@ApiModel(description = "财务定时模块-新建模块化项目入参")
public class FinanceModelDto implements Serializable {
    @ApiModelProperty(value = "模块化ID")
    private Long id;

    @ApiModelProperty(value = "模块化名称")
    private String modelName;

    @ApiModelProperty(value = "填报要求")
    private String fillingRequirements;

    @ApiModelProperty(value = "频率：0每月，1每季，2每日")
    private Integer frequencyType;

    @ApiModelProperty(value = "时间节点")
    private String timeNode;

    @ApiModelProperty(value = "推送日")
    private String pushTime;

    @ApiModelProperty(value = "预警日")
    private String earlyWarning;

    @ApiModelProperty(value = "红灯日")
    private String redWarning;

    @ApiModelProperty(value = "负责人工号")
    private String managerCode;

    @ApiModelProperty(value = "执行人工号")
    private String[] executeCode;

    @ApiModelProperty(value = "上报模块")
    private String uploadRequirements;

    @ApiModelProperty(value = "上报模块")
    private String remark;

    @ApiModelProperty(value = "是否邮件通知")
    private Integer emailType;

    @ApiModelProperty(value = "0正常，1关闭")
    private Integer status;

    //    @ApiModelProperty(value = "上传的附件ID")
//    private String fileUpload;
//
//    @ApiModelProperty(value = "上传的附件名称")
//    private String fileName;
    @ApiModelProperty(value = "附件信息")
    List<UploadVo> uploadVos;
    /**
     * 1：季度1
     * 2：季度2
     * 3：季度3。
     * 只有当频率为季度的时候
     */
    private Integer quarter;
    private Integer level;
    private Integer earlyWarningMonth;
    private Integer pushTimeMonth;
}
