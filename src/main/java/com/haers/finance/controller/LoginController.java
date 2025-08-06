package com.haers.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.constant.RedisConstant;
import com.haers.finance.dto.LoginUserDto;
import com.haers.finance.dto.SysUserRoleDto;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.enums.QuerySysUser;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceSysPermsMapper;
import com.haers.finance.service.BaseService;
import com.haers.finance.service.FinanceSysUserRoleService;
import com.haers.finance.service.FinanceSysUserService;
import com.haers.finance.utils.Assert;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.JwtUtil;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.json.EntityJsonUtil;
import com.haers.finance.vo.FinanceRoleVo;
import com.haers.finance.vo.LoginRole;
import com.haers.finance.vo.LoginUserVo;
import com.haers.finance.vo.QwLoginVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static com.haers.finance.shiro.TokenRealm.GLOBE_SALT;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/2 16:10
 */
@Api(tags = "财务定时模块-用户管理")
@Slf4j
@RestController
@RequestMapping("/user")
public class LoginController extends BaseToolV1 {
    @Autowired
    private RedisUtils redisUtil;
    @Autowired
    private JwtUtil jwtUtil;
    @Resource
    private FinanceSysUserService financeSysUserService;
    @Resource
    private FinanceSysPermsMapper financeSysPermsMapper;
    @Resource
    private FinanceSysUserRoleService financeSysUserRoleService;
    @Resource
    private BaseService baseService;

    @ApiOperation(value = "登录", httpMethod = "POST")
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public Result<?> login(@RequestBody LoginUserDto user) {
        log.info("用户登录，登录账号：{}，密码：{}", user.getUserName(), user.getPassWord());
        if (StringUtils.isEmpty(user.getUserName()) || StringUtils.isEmpty(user.getPassWord())) {
            return Result.failed(ReturnCode.PARA_NULL);
        }
        // 通过用户名获取用户信息
        FinanceSysUser sysUser = financeSysUserService.getOne(
                new QueryWrapper<FinanceSysUser>()
                        .eq("user_name", user.getUserName())
                        .eq("is_del", 0)
        );
        if (null == sysUser) {
            log.error("用户登录,该账号不存在,参数{}", user);
            return Result.failed(ReturnCode.USER_NO_USER);
        }
        // 传入密码进行 SHA-256 哈希后，和数据库密码进行对比
        String shaPwd = new SimpleHash("SHA-256",
                user.getPassWord(),
                ByteSource.Util.bytes(GLOBE_SALT),
                1024).toHex();
        if (!sysUser.getPassword().equalsIgnoreCase(shaPwd)) {
            log.error("密码错误,参数{}", user);
            return Result.failed(ReturnCode.USER_NO_PASSWORD);
        }
        // 验证成功，生成 JWT
        String token = jwtUtil.getToken(user.getUserName(), System.currentTimeMillis());
        LoginUserVo loginUserVo = new LoginUserVo();
        List<LoginRole> loginSys = financeSysPermsMapper.getRoleSys(sysUser.getId());
        try {
            BeanUtils.copyProperties(loginUserVo, sysUser);
            loginUserVo.setRoles(loginSys);
        } catch (Exception e) {
            log.error("用户登录数据转换错误，参数{}", user, e);
            return Result.failed(ReturnCode.ERROR);
        }
        loginUserVo.setToken(token);
        redisUtil.set(RedisConstant.PREFIX_SHIRO_JWT + token, loginUserVo, 7200);
        redisUtil.set(RedisConstant.PREFIX_SHIRO_JWT_USERID + loginUserVo.getUserName(), loginUserVo, 7200);
        return Result.succeed(loginUserVo);
    }


    @ApiOperation(value = "获取当前登录用户权限", httpMethod = "POST")
    @RequestMapping(value = "/getRoleList", method = RequestMethod.POST)
    public Result<?> getRoleList(HttpServletRequest request) {
        LoginUserVo financeSysUser = financeSysUser(request);
        List<FinanceRoleVo> financeRoleVos = financeSysPermsMapper.getRoleList(financeSysUser.getId());
        return Result.succeed(financeRoleVos);
    }


    @ApiOperation(value = "获取账号列表", httpMethod = "POST")
    @RequestMapping(value = "/getUserList", method = RequestMethod.POST)
    public Result<?> getUserList(@RequestBody QuerySysUser query) {
        log.info("获取账号列表，分页，参数{}", query.toString());
        return financeSysUserService.getUserList(query);
    }

    @ApiOperation(value = "获取当前角色", httpMethod = "GET")
    @RequestMapping(value = "/getRoleNames", method = RequestMethod.GET)
    public Result<?> getRoleNames() {
        return Result.succeed(getSysRoleNames());
    }

    @ApiOperation(value = "修改用户角色身份", httpMethod = "POST")
    @RequestMapping(value = "/updateUserRole", method = RequestMethod.POST)
    public Result<?> updateUserRole(@RequestBody SysUserRoleDto sysUserRoleDto) {
        log.info("修改用户身份，参数{}", sysUserRoleDto.toString());
        Assert.isNull(sysUserRoleDto.getWorkCode(), "修改用户角色身份");
        Assert.isNull(sysUserRoleDto.getRoleId(), "修改用户角色身份");
        return financeSysUserRoleService.updateUserRole(sysUserRoleDto);
    }

    @ApiOperation(value = "注销登录", httpMethod = "GET")
    @RequestMapping(value = "/logout", method = RequestMethod.GET)
    public Result<?> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return null;
        }
        long time = redisUtil.getExpire(RedisConstant.PREFIX_SHIRO_JWT + token);
        redisUtil.del(RedisConstant.PREFIX_SHIRO_JWT + token);
        redisUtil.set(RedisConstant.PREFIX_SHIRO_JWT_LOGOUT + token, 1, time);
        return Result.succeed("注销成功！");
    }

    @ApiOperation(value = "企业微信根据code生成TOKEN", httpMethod = "POST")
    @RequestMapping(value = "/qw/login", method = RequestMethod.POST)
    public Result<?> qWlogin(@RequestParam("code") String code) {
        log.info("企微授权登录--------qwCode{}", code);
        String accessToken = baseService.getAccessToken();
        String body = FinanceTaskUtils.getCodeUser(accessToken, code);
        QwLoginVo qwLoginVo = EntityJsonUtil.entityJson(body, QwLoginVo.class);
        if (null == qwLoginVo.getErrcode() || !"0".equals(qwLoginVo.getErrcode())) {
            log.error("企微授权登录--------qwCode:{}不存在，禁止登录！", code);
            return Result.failed(ReturnCode.USER_NO_USER);
        }
//        if (redisUtil.hasKey(RedisConstant.PREFIX_SHIRO_JWT_USERID + qwLoginVo.getUserid())) {
//            return Result.succeed((LoginUserVo) redisUtil.get(RedisConstant.PREFIX_SHIRO_JWT_USERID + qwLoginVo.getUserid()));
//        }
        // 通过用户名获取用户信息
        FinanceSysUser sysUser = financeSysUserService.getOne(
                new QueryWrapper<FinanceSysUser>()
                        .eq("user_name", qwLoginVo.getUserid())
                        .eq("is_del", 0)
        );
        if (null == sysUser) {
            log.error("企微授权登录--------qwCode{}未在库中匹配上，禁止登录！", code);
            return Result.failed(ReturnCode.USER_NO_USER);
        }
        String token = jwtUtil.getToken(code, System.currentTimeMillis());
        LoginUserVo loginUserVo = new LoginUserVo();
        List<LoginRole> loginSys = financeSysPermsMapper.getRoleSys(sysUser.getId());
        try {
            BeanUtils.copyProperties(loginUserVo, sysUser);
            loginUserVo.setRoles(loginSys);
        } catch (Exception e) {
            log.error("企微授权登录--------qwCode{}，转换错误上，禁止登录！", code);
            return Result.failed(ReturnCode.ERROR);
        }
        loginUserVo.setToken(token);
        redisUtil.set(RedisConstant.PREFIX_SHIRO_JWT + token, loginUserVo, 7200);
        redisUtil.set(RedisConstant.PREFIX_SHIRO_JWT_USERID + loginUserVo.getUserName(), loginUserVo, 7200);
        return Result.succeed(loginUserVo);
    }

//    @RequiresRoles("admin")
//    @GetMapping("/admin")
//    public String admin() {
//        return "admin success!";
//    }
//
//    @RequiresPermissions("query")
//    @GetMapping("/query")
//    public String query() {
//        return "query success!";
//    }
//
//    @RequiresPermissions("add")
//    @GetMapping("/add")
//    public String add() {
//        return "add success!";
//    }

}
