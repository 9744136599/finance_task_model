package com.haers.finance.aop.notNull;


import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.enums.ReturnCode;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * @Description 接口参数空值验证
 * @Author Zjt
 * @Date 2024/11/25 16:25
 */

@Slf4j
@Aspect
@Component
public class ParamCheckAop {
    /**
     * 定义有一个切入点，范围为web包下的类
     */
    @Pointcut("execution(public * com.haers.finance.*.*(..))")
    public void checkParam() {
    }

    @Before("@annotation(notNull)")
    public void doBefore(JoinPoint joinPoint, notNull notNull) {
        //获取纳米级别时间戳用于记录
        long time = System.nanoTime();
        log.info("方法={}开启参数验证，记录ID为:{}", notNull.value(), time);
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Parameter[] parameters = method.getParameters();

        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < parameters.length; i++) {
            String param = String.valueOf(args[i]);
            if (null == param || 0 >= param.length()) {
                log.error("记录ID:{}验证为空值,key名为:{}", time, parameters[i].getName());
                throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
            }
        }
    }


    /**
     * 在切入点return内容之后切入内容（可以用来对处理返回值做一些加工处理）
     *
     * @param joinPoint
     */
    @AfterReturning("checkParam()")
    public void doAfterReturning(JoinPoint joinPoint) {
    }

    /**
     * 参数非空校验，如果参数为空，则抛出ParamIsNullException异常
     *
     * @param paramName
     * @param value
     * @param parameterType
     */
    private void paramIsNull(String paramName, Object value, String parameterType) {
        if (value == null || "".equals(value.toString().trim())) {
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
    }
}
