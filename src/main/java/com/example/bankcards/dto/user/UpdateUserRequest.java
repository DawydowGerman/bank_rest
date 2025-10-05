package com.example.bankcards.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public class UpdateUserRequest {
    @Schema(description = "User ID to update", example = "1", required = true)
    @NotNull(message = "Id must not be blank")
    private Long id;

    @Schema(description = "Updated user name", example = "Ivan Sidorov", required = true, minLength = 2, maxLength = 250)
    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 250, message = "Name must be between 2 and 250 characters")
    private String name;

    @Schema(description = "Updated email address", example = "ivan.sidorov@example.com", required = true, minLength = 6, maxLength = 254)
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email should be valid")
    @Size(min = 6, max = 254, message = "Email must be between 6 and 254 characters")
    private String email;

    public UpdateUserRequest() {
    }

    public UpdateUserRequest(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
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