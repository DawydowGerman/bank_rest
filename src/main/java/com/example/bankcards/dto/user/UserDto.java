package com.example.bankcards.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;

public class UserDto {
    @Schema(description = "Unique user identifier", example = "1")
    private Long id;

    @Schema(description = "User's full name", example = "Ivan Petrov")
    private String name;

    @Schema(description = "User email address", example = "ivan.petrov@example.com")
    private String email;

    public UserDto() {
    }

    public UserDto(Long id, String email, String name) {
        this.id = id;
        this.email = email;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}