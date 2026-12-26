package com.careerguide.common;

/**
 * 管理端接口的角色兜底校验。
 *
 * 拦截器已按 /api/admin 前缀挡过一道，这里再兜一层——
 * 万一以后有人改了拦截器规则，Service 层还能拦住学生。
 * 抽出来是为了不在每个管理端 Service 里重复同一段判断。
 */
public final class AdminGuard {

    public static LoginUser require() {
        LoginUser me = UserContext.requireLogin();
        if (!"ADMIN".equals(me.getRole())) {
            throw new BizException(403, "无管理权限");
        }
        return me;
    }

    private AdminGuard() {
    }
}
