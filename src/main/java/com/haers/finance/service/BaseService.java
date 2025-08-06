package com.haers.finance.service;

import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.enums.Result;
import com.haers.finance.vo.FinanceUserCascade;

import java.util.List;
import java.util.Map;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/17 10:25
 */
public interface BaseService {

    FinanceUser getUser(String code);

    List<FinanceUser> getUser();

    String getAccessToken();

    Result<?> createUser();

    List<FinanceDepartment> getDepartment();
}
