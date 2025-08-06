package com.haers.finance.vo;

import lombok.Data;

/**
 * @Description 返回的权限key
 * @Author Zjt
 * @Date 2025/1/7 10:05
 */
@Data
public class FinanceRoleVo {
    private String permissionsName;
    private String permission;
    private String resourceType;
}
