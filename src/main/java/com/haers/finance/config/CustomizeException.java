package com.haers.finance.config;

import com.haers.finance.enums.ReturnCode;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author
 * @date 2023/7/11$ 15:55$
 * @description 自定义异常
 * @see ResponseStatus
 * @since
 */
public class CustomizeException extends RuntimeException {

    private Integer code;
    private String msg;

    public CustomizeException(String msg) {
        super(msg);
        this.msg = msg;
    }
    public CustomizeException(Integer code,String msg) {
        this.code = code;
        this.msg = msg;
    }
    public CustomizeException(ReturnCode returnCode) {
        this.code = returnCode.getCode();
        this.msg = returnCode.getValue();
    }

    public CustomizeException(Integer code) {
        this.code = code;
        this.msg=ReturnCode.getReturnByCode(code);
    }
}
