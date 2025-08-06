package com.haers.finance.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 级联处理
 * @Author Zjt
 * @Date 2024/12/17 19:21
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FinanceUserCascade {
    private String value;
    private String label;
    private String parentCode;

    private List<FinanceUserCascade> children=new ArrayList<>();

    public FinanceUserCascade(String value, String label, String parentCode) {
        this.value = value;
        this.label = label;
        this.parentCode = parentCode;
    }

    public FinanceUserCascade() {
    }


    public void addChild(FinanceUserCascade child) {
        this.children.add(child);
    }

    public List<FinanceUserCascade> getChildren() {
        return this.children;
    }
}
