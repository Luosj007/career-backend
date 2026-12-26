package com.careerguide.common;

/**
 * 统一响应体：所有接口都用这一种结构返回。
 * code = 200 成功，非 200 失败；message 给提示；data 放具体内容。
 * 只出不进（Jackson 序列化只读 getter），做成不可变对象。
 */
public class Result<T> {

    private final int code;
    private final String message;
    private final T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "ok", data);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
