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
 * @since 2025年03月04日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_model_file")
public class FinanceModelFile implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 模块化ID
     */
    @TableField("finance_id")
    private Long financeId;

    /**
     * 文件名称
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 删除标记，0正常，1删除
     */
    @TableField("is_del")
    private Integer isDel;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;


    public FinanceModelFile(Long id, Long financeId, String fileName, Integer isDel, Date createTime) {
        this.id = id;
        this.financeId = financeId;
        this.fileName = fileName;
        this.isDel = isDel;
        this.createTime = createTime;
    }

    public FinanceModelFile() {
    }

    public FinanceModelFile(Long id, Long financeId, String fileName) {
        this.id = id;
        this.financeId = financeId;
        this.fileName = fileName;
        this.isDel = 0;
        this.createTime = new Date();
    }
}
