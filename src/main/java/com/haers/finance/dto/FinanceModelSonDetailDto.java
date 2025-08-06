package com.haers.finance.dto;

import com.haers.finance.vo.UploadVo;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @Description 子任务提交DTO
 * @Author Zjt
 * @Date 2024/12/23 10:07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@ApiModel(description = "财务定时模块-新建模块化项目入参")
public class FinanceModelSonDetailDto implements Serializable {
    private String financeModelSonDetailId;
    private String commitText;
    List<UploadVo> uploadVos;
}
