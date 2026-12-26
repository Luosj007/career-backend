package com.careerguide.common;

/**
 * 用 ThreadLocal 保存「当前请求是谁」，Service 层随时能取到登录人。
 * 拦截器 finally 里必须 clear()，否则线程池复用会串号。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 取当前登录人，未登录直接抛 401 */
    public static LoginUser requireLogin() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "未登录");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
