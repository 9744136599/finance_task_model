package com.haers.finance.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.constant.FinanceSystemConstant;
import com.haers.finance.entity.*;
import com.haers.finance.enums.Result;
import com.haers.finance.service.*;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.json.EntityJsonUtil;
import com.haers.finance.vo.FinanceUserCascade;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.haers.finance.shiro.TokenRealm.GLOBE_SALT;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/17 10:25
 */
@Slf4j
@Service
public class BaseServiceImpl implements BaseService {
    @Value("${key.redis.allUser}")
    private String userAllKey;
    @Value("${key.redis.accessToken}")
    private String qWtoken;
    @Value("${key.redis.departMent}")
    private String userdepartMent;

    @Value("${qywx.Secret}")
    private String Secret;

    @Value("${qywx.CorpID}")
    private String CorpID;

    @Resource
    private RedisUtils redisUtils;
    @Resource
    private FinanceUserService financeUserService;
    @Resource
    private FinanceDepartmentService financeDepartmentService;
    @Resource
    private FinanceCompanyService financeCompanyService;
    @Resource
    private FinanceSysUserService financeSysUserService;
    @Resource
    private FinanceSysUserRoleService financeSysUserRoleService;

    @Override
    public FinanceUser getUser(String code) {
        log.info("获取单个用户开始，码值{}", code);
        return null;
    }


    /**
     * 获取Redis中存储的用户数据
     *
     * @return 用户列表数据
     */
    @Override
    public List<FinanceUser> getUser() {
        log.info("获取缓存中的用户数据-------开始。");
        List<FinanceUser> financeUsers = new ArrayList<>();
        if (redisUtils.hasKey(userAllKey)) {
            String json = (String) redisUtils.get(userAllKey);
            financeUsers = EntityJsonUtil.entityListJson(json, FinanceUser.class);
            log.info("获取缓存中的用户数据-------结束。");
            return financeUsers;
        }
        log.info("获取缓存中的用户数据-------已过期，重新获取。");
        financeUsers = financeUserService.list(new QueryWrapper<FinanceUser>().eq("is_del", "0"));
        //获取到新数据后转为json字符串存放到redis中，过期时间设置为7200秒
        redisUtils.set(userAllKey, JSONUtil.toJsonStr(financeUsers), 7200);
        log.info("获取缓存中的用户数据-------重新获取结束。");
        return financeUsers;
    }

    @Override
    public String getAccessToken() {
        String accessToken = null;
        if (redisUtils.hasKey(qWtoken)) {
            accessToken = (String) redisUtils.get(qWtoken);
        } else {
            accessToken = FinanceTaskUtils.getAccessToken(CorpID, Secret);
            redisUtils.set(qWtoken, accessToken, 7199);
        }
        return accessToken;
    }


    @Override
    public Result<?> createUser() {
        List<FinanceUser> financeUsers = financeUserService.list(
                new QueryWrapper<FinanceUser>()
                        .eq("is_del", "0")
        );
        List<FinanceSysUser> financeSysUsers = new ArrayList<>();
        for (FinanceUser f : financeUsers) {
            String shaPwd = new SimpleHash("SHA-256",
                    "Haers" + f.getWorkCode(),
                    ByteSource.Util.bytes(GLOBE_SALT),
                    1024).toHex();
            FinanceSysUser financeSysUser = new FinanceSysUser(f.getWorkCode(), shaPwd, f.getWorkName(), f.getPositionName(), f.getWorkCode());
            financeSysUsers.add(financeSysUser);
        }
        financeSysUserService.saveBatch(financeSysUsers);
//        finance_sys_user_role
        List<FinanceSysUserRole> financeSysUserRoles = new ArrayList<>();
        for (FinanceSysUser f : financeSysUsers) {
            FinanceSysUserRole financeSysUserRole = new FinanceSysUserRole(f.getId(), Long.decode(FinanceSystemConstant.USER), f.getWorkCoke());
            financeSysUserRoles.add(financeSysUserRole);
        }
        financeSysUserRoleService.saveBatch(financeSysUserRoles);
        return Result.succeed("完成");
    }

    @Override
    public List<FinanceDepartment> getDepartment() {
        log.info("获取缓存中的部门数据-------开始。");
        List<FinanceDepartment> financeDepartments = new ArrayList<>();
        if (redisUtils.hasKey(userdepartMent)) {
            String json = (String) redisUtils.get(userdepartMent);
            financeDepartments = EntityJsonUtil.entityListJson(json, FinanceDepartment.class);
            log.info("获取缓存中的部门数据-------结束。");
            return financeDepartments;
        }
        log.info("获取缓存中的部门数据-------已过期，重新获取。");
        financeDepartments = financeDepartmentService.list(new QueryWrapper<FinanceDepartment>().eq("is_del", "0"));
        //获取到新数据后转为json字符串存放到redis中，过期时间设置为7200秒
        redisUtils.set(userdepartMent, JSONUtil.toJsonStr(financeDepartments), 7200);
        log.info("获取缓存中的部门数据-------重新获取结束。");
        return financeDepartments;
    }


}
