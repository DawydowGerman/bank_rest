package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;
import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.service.CardServiceImpl;
import com.example.bankcards.service.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@Tag(name = "Admin Management", description = "Administrator operations for managing users and cards")
public class AdminController {
    private final UserServiceImpl userService;
    private final CardServiceImpl cardService;

    @Autowired
    public AdminController(UserServiceImpl userService, CardServiceImpl cardService) {
        this.userService = userService;
        this.cardService = cardService;
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create new user", description = "Create a new user account (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    public UserDto saveUser(@Valid @RequestBody NewUserRequest newUserRequest) {
        return userService.saveUser(newUserRequest);
    }

    @PostMapping("/cards")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create new card", description = "Create a new bank card for a user (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Card created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    public CardDto saveCard(@Valid @RequestBody NewCardRequest newCardRequest) {
        return cardService.saveCard(newCardRequest);
    }

    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get all users", description = "Retrieve list of all registered users (Admin only)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved users list")
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get user by ID", description = "Retrieve specific user details by user ID (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public UserDto getUserById(@PathVariable Long userId) {
        return userService.getUserById(userId);
    }

    @GetMapping("/cards")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get all cards", description = "Retrieve list of all bank cards (Admin only)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved cards list")
    public List<CardDto> getAllCards() {
        return cardService.getAllCards();
    }

    @PatchMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update user", description = "Update user information (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public UserDto update(@Valid @RequestBody UpdateUserRequest userRequestDTO) {
        return userService.update(userRequestDTO);
    }

    @PatchMapping("/cards/block/{cardId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Block card", description = "Admin block of a bank card (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Card blocked successfully"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public CardDto blockCard(@PathVariable(name = "cardId") Long cardId) {
        return cardService.blockCard(cardId);
    }

    @PatchMapping("/cards/activate/{cardId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate card", description = "Admin activation of a blocked card (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Card activated successfully"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public CardDto activateCard(@PathVariable(name = "cardId") Long cardId) {
        return cardService.activateCard(cardId);
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete user", description = "Permanently delete a user account (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public void removeUser(@PathVariable(name = "userId") Long id) {
        userService.remove(id);
    }

    @DeleteMapping("/cards/{cardId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete card", description = "Permanently delete a bank card (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Card deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public void removeCard(@PathVariable(name = "cardId") Long cardId) {
        cardService.remove(cardId);
    }
}