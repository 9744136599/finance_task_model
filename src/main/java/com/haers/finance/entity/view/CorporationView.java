package com.haers.finance.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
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
@TableName("Corporation_view")
public class CorporationView implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("上级公司编码")
    private String superiorCompanyCode;

    @TableField("公司编码")
    private String companyCode;

    @TableField("上级公司名称")
    private String superiorCompanyName;

    @TableField("是否生效")
    private Boolean status;

    @TableField("公司名称")
    private String companyName;


}
