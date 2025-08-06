package com.haers.finance.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class FinanceModelPageVO {
    private static final long serialVersionUID = 1L;
    private Integer OrderIndex;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 模块名称
     */

    private String modelName;

    /**
     * 填报要求
     */

    private String fillingRequirements;

    /**
     * 频率：0每月，1每季，2每日
     */

    private Integer frequencyType;

    private String frequencyTypeStr;

    /**
     * 时间节点
     */

    private String timeNode;

    /**
     * 推送日
     */

    private String pushTime;

    /**
     * 预警时间
     */

    private String earlyWarning;

    /**
     * 红灯时间
     */

    private String redWarning;

    /**
     * 负责人名字
     */

    private String managerName;
    /**
     * 负责人ID
     */
    private String managerCode;

    /**
     * 上传要求
     */

    private String uploadRequirements;

    /**
     * 备注
     */

    private String remark;

    /**
     * 邮件通知状态，0启用，1，关闭
     */

    private Integer emailType;

    /**
     * 该模块状态，0正常，1关闭
     */

    private Integer status;

    /**
     * 执行人姓名
     */

    private String executeNames;

    /**
     *
     */
    private Date createTime = new Date();


    private Date updateTime;

    private Integer level;

    /**
     * '0上个月，1本月',
     */
    private Integer earlyWarningMonth;

    /**
     * '1：季度1\n2：季度2   \n3：季度3。只有当频率为季度的时候'
     */
    private Integer quarter;

    /**
     * 0上个月，1本月',
     */
    private Integer pushTimeMonth;

    /**
     * 上传的文件ID
     */
    private Long fileUpload;

    /**
     * 上传的文件名称
     */
    private String fileUploadName;

    /**
     * 上传的文件下载地址
     */
    private String fileUploadUrl;

}
