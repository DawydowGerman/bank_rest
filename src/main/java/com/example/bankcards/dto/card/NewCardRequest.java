package com.example.bankcards.dto.card;

import com.example.bankcards.entity.enums.Status;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

public class NewCardRequest {
    @Schema(description = "16-digit card number", example = "1234567890123456", required = true, minLength = 16, maxLength = 16)
    @NotBlank(message = "Card number is required")
    @Size(min = 19, max = 19, message = "Card number must be exactly 19 digits")
    private String cardNumber;

    @Schema(description = "Name of card holder", example = "IVAN PETROV", required = true, minLength = 2, maxLength = 255)
    @NotBlank(message = "Card holder name is required")
    @Size(min = 2, max = 255, message = "Card holder name must be between 2 and 255 characters")
    private String cardHolderName;

    @Schema(description = "Card expiry date", example = "2025-12-31", required = true)
    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;

    @Schema(description = "Initial card status", example = "ACTIVATED", required = true, allowableValues = {"ACTIVATED", "BLOCKED", "EXPIRED", "BLOCK_REQUESTED"})
    @NotNull(message = "Status is required")
    private Status status;

    @Schema(description = "Initial card balance", example = "1000.00", required = true, minimum = "0.00")
    @NotNull(message = "Balance is required")
    @DecimalMin(value = "0.00", message = "Balance cannot be negative")
    @Digits(integer = 15, fraction = 2, message = "Balance must have up to 15 integer digits and 2 decimal places")
    private BigDecimal balance;

    @Schema(description = "ID of user who owns the card", example = "1", required = true)
    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    public NewCardRequest() {
    }

    public NewCardRequest(String cardNumber, String cardHolderName, LocalDate expiryDate,
                   Status status, BigDecimal balance, Long userId) {
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryDate = expiryDate;
        this.status = status;
        this.balance = balance;
        this.userId = userId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}