package com.careerguide.common;

/**
 * 业务异常：业务逻辑里主动抛出，带一个业务错误码。
 * 例如「名称重复」抛 new BizException(409, "该专业已存在")。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
