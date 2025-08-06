package com.haers.finance.vo;

import lombok.Data;

/**
 * @Description 汇总-项目VO
 * @Author Zjt
 * @Date 2024/12/31 9:07
 */
@Data
public class SummaryModelDetail {
    private String typeName;
    private Integer num;

    public SummaryModelDetail(String typeName, Integer num) {
        this.typeName = typeName;
        this.num = num;
    }

    public SummaryModelDetail() {
    }
}
