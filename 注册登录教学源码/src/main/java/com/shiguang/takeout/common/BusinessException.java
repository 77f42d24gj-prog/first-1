package com.shiguang.takeout.common;

public class BusinessException extends RuntimeException {
    private ResultCode resultCode;
    private String msg;

    public BusinessException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
        this.msg = resultCode.getMsg();
    }

    public BusinessException(ResultCode resultCode, String msg) {
        super(msg);
        this.resultCode = resultCode;
        this.msg = msg;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }

    public String getMsg() {
        return msg;
    }
}
