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
@TableName("complete_file")
public class CompleteFile implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 模块id
     */
    @TableField("finance_model_detail_id")
    private Long financeModelDetailId;

    /**
     * 模块子id
     */
    @TableField("finance_model_son_detail_id")
    private Long financeModelSonDetailId;

    /**
     * 上传人id
     */
    @TableField("upload_id")
    private Long uploadId;

    /**
     * 上传路径
     */
    @TableField("path")
    private String path;

    /**
     * 删除状态：0正常，1失败
     */
    @TableField("is_del")
    private Integer isDel = 0;

    @TableField("create_time")
    private Date createTime = new Date();

    /**
     * 上传路径
     */
    @TableField("file_name")
    private String fileName;


    public CompleteFile(Long financeModelDetailId, Long financeModelSonDetailId, Long uploadId, String path, String fileName) {
        this.financeModelDetailId = financeModelDetailId;
        this.financeModelSonDetailId = financeModelSonDetailId;
        this.uploadId = uploadId;
        this.path = path;
        this.fileName = fileName;
    }

    public CompleteFile() {
    }
}
