package com.example.bankcards.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public class RegisterRequest {
    @Schema(description = "User's full name", example = "Ivan Petrov", required = true, minLength = 2, maxLength = 250)
    private String name;

    @Schema(description = "User email address", example = "ivan.petrov@example.com", required = true)
    private String email;

    @Schema(description = "User password", example = "securePassword123", required = true, minLength = 6)
    private String password;

    public RegisterRequest() {
    }

    public RegisterRequest(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}