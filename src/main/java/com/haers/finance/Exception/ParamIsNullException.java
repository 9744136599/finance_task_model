package com.haers.finance.Exception;

import lombok.Getter;
import lombok.Setter;

/**
 * @Description 自定义异常
 * @Author Zjt
 * @Date 2024/11/25 16:30
 */
@Getter
@Setter
public class ParamIsNullException extends RuntimeException {
    private Integer code;
    private String msg;

    public ParamIsNullException(Integer code, String msg) {
        super("");
        this.code = code;
        this.msg = msg;
    }

    @Override
    public String getMessage() {
        return "Required " + this.code + " parameter \'" + this.msg + "\' must be not null !";
    }
}
