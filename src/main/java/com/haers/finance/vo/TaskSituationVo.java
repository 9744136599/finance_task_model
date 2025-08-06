package com.haers.finance.vo;

import io.swagger.models.auth.In;
import lombok.Data;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/2 10:09
 */
@Data
public class TaskSituationVo {
    private String userName;
    private Integer completedNum;
    //红灯数
    private Integer incompleteNum;

    private Integer performNum;
}
