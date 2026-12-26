package com.careerguide.dto;

/**
 * 登录成功后的返回：token + 用户基本信息。
 * 前端拿到 token 存起来，之后每次请求带在 Authorization 头里。
 */
public class LoginResponse {

    private String token;
    private Long id;
    private String username;
    private String role;

    public LoginResponse() {
    }

    public LoginResponse(String token, Long id, String username, String role) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
