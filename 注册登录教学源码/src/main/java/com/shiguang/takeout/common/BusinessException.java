package com.shiguang.takeout.common;

/**
 * 业务异常
 */
public class BusinessException extends RuntimeException {
    private ResultCode resultCode;

    // 原有构造：只传消息
    public BusinessException(String message) {
        super(message);
    }

    // 接收 ResultCode 枚举，使用枚举自带 msg
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    // 新增：枚举code + 自定义提示文字（用来拼接剩余次数）
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}
