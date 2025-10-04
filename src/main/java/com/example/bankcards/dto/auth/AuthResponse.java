package com.example.bankcards.dto.auth;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

public class AuthResponse {
    @Schema(description = "JWT authentication token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "List of user roles", example = "[\"ROLE_USER\", \"ROLE_ADMIN\"]")
    private List<String> roles;

    @Schema(description = "User email address", example = "ivan.petrov@example.com")
    private String email;

    @Schema(description = "User's full name", example = "Ivan Petrov")
    private String name;

    @Schema(description = "Token type", example = "Bearer")
    private String type = "Bearer";

    public AuthResponse() {
    }

    public AuthResponse(String token, List<String> roles, String email, String name) {
        this.token = token;
        this.roles = roles;
        this.email = email;
        this.name = name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}