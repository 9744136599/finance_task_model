package com.haers.finance.aop.token;

import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.TokenUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/11/28 13:36
 */
@Slf4j
@Aspect
@Component
public class TokenAop {

    @Value("${key.aesKey}")
    private String aesKey;
    @Autowired
    private RedisUtils redisUtils;



    @Before("@annotation(accessToken)")
    public void doBefore(JoinPoint joinPoint, AccessToken accessToken) {

    }

}
