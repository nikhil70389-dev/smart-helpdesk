package com.helpdesk.smarthelpdesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UserUpdateRequest {
    @NotBlank
    private  String newUserName;
    @Email
    private   String newEmail;

    public UserUpdateRequest(String newUserName, String newEmail) {
        this.newUserName = newUserName;
        this.newEmail = newEmail;
    }

    public String getNewUserName() {
        return newUserName;
    }

    public void setNewUserName(String newUserName) {
        this.newUserName = newUserName;
    }

    public String getNewEmail() {
        return newEmail;
    }

    public void setNewEmail(String newEmail) {
        this.newEmail = newEmail;
    }
}
