package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.service.CardServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/user")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@Validated
@Tag(name = "User Operations", description = "User operations for managing own cards and transfers")
public class UserController {
    private final CardServiceImpl cardService;

    @Autowired
    public UserController(CardServiceImpl cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/cards/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get user's cards", description = "Retrieve paginated list of cards belonging to a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user's cards"),
            @ApiResponse(responseCode = "403", description = "Access denied - can only view own cards"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public List<CardDto> getAllCardsByUserId(@PathVariable(name = "userId") Long userId,
                                             @RequestParam(defaultValue = "0") Integer from,
                                             @RequestParam(defaultValue = "10") Integer size) {
        return cardService.getAllCardsByUserId(userId, from, size);
    }

    @GetMapping("/cards/balance/{cardNumber}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get card balance", description = "Check balance of a specific card by card number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved balance"),
            @ApiResponse(responseCode = "403", description = "Access denied - can only check own cards"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public BigDecimal getBalanceByCardNumber(@PathVariable(name = "cardNumber")String cardNumber) {
        return cardService.getBalanceByCardNumber(cardNumber);
    }

    @PatchMapping("/cards/block/{cardNumber}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Request card block", description = "User requests to block their own card")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Block request submitted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied - can only block own cards"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public CardDto requestToBlockCard(@PathVariable(name = "cardNumber") String cardNumber) {
        return cardService.requestToBlockCard(cardNumber);
    }

    @PatchMapping("/cards/transfer/{fromCardId}/{toCardId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Transfer money", description = "Transfer money between user's own cards")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transfer completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid transfer - insufficient funds or same card"),
            @ApiResponse(responseCode = "403", description = "Access denied - can only transfer between own cards"),
            @ApiResponse(responseCode = "404", description = "One or both cards not found")
    })
    public boolean transferMoney(@PathVariable String fromCardId,
                                 @PathVariable String toCardId,
                                 @RequestParam BigDecimal amount) {
        return cardService.transferMoney(fromCardId, toCardId, amount);
    }
}