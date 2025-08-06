package com.haers.finance.service;

import com.haers.finance.entity.FinanceUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Result;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
public interface FinanceUserService extends IService<FinanceUser> {


    Result<?> hrUserPulling();

    Result<?> subOrdinateQuery();
    //根据工号获取单个用户
    FinanceUser getOneUser(String workCode);
}
