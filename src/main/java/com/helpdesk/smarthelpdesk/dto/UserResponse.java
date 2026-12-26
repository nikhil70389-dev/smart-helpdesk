package com.helpdesk.smarthelpdesk.dto;

import com.helpdesk.smarthelpdesk.enums.UserRole;

public class UserResponse {

    private final Long userId;
    private String userName;
    private String email;
    private final UserRole role;

    public UserResponse(Long userId, String userName, String email, UserRole role) {
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getRole(){return this.role;}
}
