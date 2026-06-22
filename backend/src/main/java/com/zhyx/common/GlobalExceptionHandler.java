package com.zhyx.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoResourceFoundException.class)
    public Result<String> handleNoResource(NoResourceFoundException e) throws NoResourceFoundException {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
        return Result.error("服务器错误：" + msg);
    }
}
