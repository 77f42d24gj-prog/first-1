package com.shiguang.takeout.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "登录成功"),
    BAD_REQUEST(400, "请求参数错误"),
    PASSWORD_ERROR(4001, "密码错误"),
    ACCOUNT_LOCKED(4002, "账号已锁定，请5分钟后重试");


    private Integer code;
    private String msg;
}
