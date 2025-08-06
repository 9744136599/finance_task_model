package com.haers.finance.shiro;

import com.alibaba.druid.util.StringUtils;
import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.constant.RedisConstant;
import com.haers.finance.entity.FinancePermissions;
import com.haers.finance.entity.FinanceSysRole;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.service.FinanceSysUserService;
import com.haers.finance.utils.JwtUtil;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.vo.LoginUserVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

/**
 * @Description tokenRealm用于配置认证和权限等
 * @Author Zjt
 * @Date 2025/1/2 15:20
 */
@Slf4j
@Configuration
public class TokenRealm extends AuthorizingRealm {
    public final static String GLOBE_SALT = "H123456789abcdefg";

    @Autowired
    private FinanceSysUserService sysUserService;
    @Autowired
    private RedisUtils redisUtil;
    @Autowired
    private JwtUtil jwtUtil;

    // 这个方法要重写，debug源码得知shiro会判断token的类型是不是自己支持的类型，不重写的话会报错
    @Override
    public boolean supports(AuthenticationToken authenticationToken) {
        return authenticationToken instanceof JwtToken;
    }

    /**
     * @MethodName doGetAuthorizationInfo
     * @Description 权限配置类，用于获取返回用户配置的角色和权限
     * @Param principalCollection
     * @Return AuthorizationInfo
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        // 获取身份标识
        // getPrimaryPrincipal() 获取的是 doGetAuthenticationInfo() 返回对象 SimpleAuthenticationInfo 的身份标识 SimplePrincipalCollection 对象。
        FinanceSysUser principal = (FinanceSysUser) principals.getPrimaryPrincipal();
        System.out.println(principal);

        // 通过用户名获取角色权限集合
        FinanceSysUser user = sysUserService.listRolePermByName(principal.getUserName());
        System.out.println(user);
        // 添加角色和权限
        SimpleAuthorizationInfo simpleAuthorizationInfo = new SimpleAuthorizationInfo();
        for (FinanceSysRole role : user.getRoles()) {
            //添加角色
            simpleAuthorizationInfo.addRole(role.getRoleName());
            //添加权限
            for (FinancePermissions permissions : role.getPermissions()) {
                simpleAuthorizationInfo.addStringPermission(permissions.getPermissionsName());
            }
        }
        return simpleAuthorizationInfo;
    }

    /**
     * @return
     * @MethodName doGetAuthenticationInfo
     * @Description 认证配置类，用于获取返回用户的凭证信息（用户名、密码）
     * @Param authenticationToken
     * @Return AuthenticationInfo
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        if (StringUtils.isEmpty((String) authenticationToken.getPrincipal())) {
            return null;
        }
        // JwtToken 中重写 getPrincipal 方法
        String token = authenticationToken.getPrincipal().toString();
        if (!jwtUtil.verify(token)) {
            throw new ParamIsNullException(ReturnCode.USER_NO_LOGIN.getCode(),"token已失效，请重新登录");
        }
        //验证token 是否注销
        if (redisUtil.hasKey(RedisConstant.PREFIX_SHIRO_JWT_LOGOUT + token)) {
            log.info("该用户已注销，请重新登录。token{}", token);
            throw new ParamIsNullException(ReturnCode.USER_NO_LOGIN.getCode(), ReturnCode.USER_NO_LOGIN.getValue());
        }
        // 从 Redis 读取用户信息
        LoginUserVo user = (LoginUserVo) redisUtil.get(RedisConstant.PREFIX_SHIRO_JWT + token);
        if (null == user) {
            throw new ParamIsNullException(ReturnCode.USER_NO_LOGIN.getCode(), ReturnCode.USER_NO_LOGIN.getValue());
        }
        // SimpleAuthenticationInfo 是 Apache Shiro 中的一个核心类，用于封装认证信息。它主要用于在认证过程中传递用户的身份信息和凭证信息。
        // 查看源码，其实主要比对 credentials（凭证）。
        SimpleAuthenticationInfo simpleAuthenticationInfo = new SimpleAuthenticationInfo(
                user,  // 身份标识  封装成 SimplePrincipalCollection，传递给 doGetAuthorizationInfo() 方法
                token, // 凭证
                this.getName()  // Realm 名称
        );
        return simpleAuthenticationInfo;
    }

    public static void main(String[] args) {
        String pwd = "123456";
        /*
         * SHA-256加密：
         * 使用SimpleHash类对原始密码进行加密。
         * 第一个参数代表使用 SHA-256 方式加密
         * 第二个参数为原始密码
         * 第三个参数为盐值
         * 第四个参数为加密次数
         * 最后用toHex()方法将加密后的密码转成String
         * */
        String shaPwd = new SimpleHash("SHA-256",
                pwd,
                ByteSource.Util.bytes(GLOBE_SALT),
                1024).toHex();
        System.out.println("shaPwd=" + shaPwd);
    }

}
