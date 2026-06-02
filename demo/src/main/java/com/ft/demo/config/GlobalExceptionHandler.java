package com.ft.demo.config;

import com.ft.common.core.pojo.ResultMsg;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResultMsg<Void> handleRuntimeException(RuntimeException e) {
        return ResultMsg.error(e.getMessage());
    }
}