package com.haers.finance.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.constant.RedisConstant;
import com.haers.finance.entity.FinanceSysRole;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.service.FinanceSysRoleService;
import com.haers.finance.service.FinanceUserService;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.json.EntityJsonUtil;
import com.haers.finance.vo.LoginUserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/19 16:20
 */
@Slf4j
public class BaseToolV1 {
    @Resource
    private RedisUtils redisUtils;
    @Value("${key.redis.allUser}")
    private String userAllKey;
    @Value("${key.redis.allReleName}")
    private String allReleName;
    @Resource
    private FinanceUserService financeUserService;
    @Resource
    private FinanceSysRoleService financeSysRoleService;

    /**
     * 获取Redis中存储的用户数据
     *
     * @return 用户列表数据
     */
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

    /**
     * 根据登录token获取用户信息
     *
     * @param request request
     * @return
     */
    public LoginUserVo financeSysUser(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return null;
        }
        return (LoginUserVo) redisUtils.get(RedisConstant.PREFIX_SHIRO_JWT + token);
    }

    /**
     * 获取Redis中存储的系统角色列表
     *
     * @return 用户列表数据
     */
    public List<FinanceSysRole> getSysRoleNames() {
        log.info("获取缓存中系统角色-------开始。");
        List<FinanceSysRole> financeSysRoles = new ArrayList<>();
        if (redisUtils.hasKey(allReleName)) {
            String json = (String) redisUtils.get(allReleName);
            financeSysRoles = EntityJsonUtil.entityListJson(json, FinanceSysRole.class);
            log.info("获取缓存中的用户数据-------结束。");
            return financeSysRoles;
        }
        log.info("获取缓存中系统角色-------已过期，重新获取。");
        financeSysRoles = financeSysRoleService.list(
                new QueryWrapper<FinanceSysRole>()
                        .eq("is_del", "0"));
        //获取到新数据后转为json字符串存放到redis中，过期时间设置为7200秒
        redisUtils.set(allReleName, JSONUtil.toJsonStr(financeSysRoles), 7200);
        log.info("获取缓存中的用户数据-------重新获取结束。");
        return financeSysRoles;
    }

}
