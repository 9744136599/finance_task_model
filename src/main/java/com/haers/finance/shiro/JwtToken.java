package com.haers.finance.shiro;

import lombok.AllArgsConstructor;
import org.apache.shiro.authc.AuthenticationToken;

/**
 * @Description 这个目的主要是在Realm的认证和授权的时候，能够获取到token
 * @Author Zjt
 * @Date 2025/1/2 15:18
 */
@AllArgsConstructor
public class JwtToken implements AuthenticationToken {
    private String token;

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }
}
