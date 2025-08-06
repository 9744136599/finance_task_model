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
 * @since 2024年12月16日
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_company")
public class FinanceCompany implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 公司编码
     */
    @TableField("company_code")
    private String companyCode;

    /**
     * 公司名称
     */
    @TableField("company_name")
    private String companyName;

    /**
     * 是否删除。0正常，1失效
     */
    @TableField("is_del")
    private Integer isDel;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;


    public FinanceCompany(String companyCode, String companyName, char c, String currentTimeStr) {
        this.companyCode = companyCode;
        this.companyName = companyName;
        this.isDel = 0;
        this.createTime = new Date();
    }
}
