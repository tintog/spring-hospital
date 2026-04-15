package com.example.springhospital.dto;

import com.example.springhospital.model.RoleType;

public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private RoleType role;

    public LoginResponse() {
    }

    public LoginResponse(String token, Long userId, String username, RoleType role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public RoleType getRole() {
        return role;
    }

    public void setRole(RoleType role) {
        this.role = role;
    }
}
