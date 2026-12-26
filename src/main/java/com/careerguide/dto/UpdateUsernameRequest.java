package com.careerguide.dto;

/**
 * 修改用户名：新名字 + 当前密码。
 *
 * 带密码是因为账号名属于登录凭据，光有 token 就能改的话，
 * token 一旦泄露，攻击者可以直接换掉用户名把主人挡在门外。
 */
public class UpdateUsernameRequest {

    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
