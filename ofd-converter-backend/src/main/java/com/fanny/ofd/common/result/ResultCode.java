package com.fanny.ofd.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {
  SUCCESS(200, "操作成功"),
  FAIL(500, "操作失败"),
  UNAUTHORIZED(401, "未登录或token失效"),
  FORBIDDEN(403, "无权限访问"),
  VALIDATE_FAILED(400, "参数校验失败");

  private final Integer code;
  private final String message;

  ResultCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}