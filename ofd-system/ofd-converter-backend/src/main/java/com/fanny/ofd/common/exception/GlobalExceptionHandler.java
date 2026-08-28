package com.fanny.ofd.common.exception;

import com.fanny.ofd.common.result.Result;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public Result<?> handleBusinessException(BusinessException e) {
    return Result.fail(e.getCode(), e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldError() != null
        ? e.getBindingResult().getFieldError().getDefaultMessage()
        : "参数校验失败";
    return Result.fail(400, message);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public Result<?> handleConstraintViolationException(ConstraintViolationException e) {
    return Result.fail(400, e.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public Result<?> handleException(Exception e) {
    e.printStackTrace();
    return Result.fail(500, "系统异常：" + e.getMessage());
  }
}