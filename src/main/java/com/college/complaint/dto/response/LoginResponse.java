package com.college.complaint.dto.response;

public class LoginResponse {

    private String message;
    private String redirectUrl;
    private UserResponse user;

    public LoginResponse() {
    }

    public LoginResponse(String message, String redirectUrl, UserResponse user) {
        this.message = message;
        this.redirectUrl = redirectUrl;
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}
