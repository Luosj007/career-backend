package com.careerguide.dto;

/**
 * 修改密码：旧密码 + 新密码。
 *
 * 必须验旧密码：否则 token 泄露后对方可以直接改密码锁死账号。
 */
public class UpdatePasswordRequest {

    private String oldPassword;
    private String newPassword;

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
