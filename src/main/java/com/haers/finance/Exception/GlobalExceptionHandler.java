package com.haers.finance.Exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haers.finance.enums.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/11/25 16:56
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @ExceptionHandler(ParamIsNullException.class)
    public ResponseEntity<Result> handleParamIsNullException(ParamIsNullException ex) {
        Result result = new Result(false, ex.getCode(), ex.getMsg());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

}
