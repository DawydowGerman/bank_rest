package com.example.bankcards.dto.card;

import com.example.bankcards.entity.enums.Status;
import java.math.BigDecimal;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

public class CardDto {
    @Schema(description = "Unique card identifier", example = "123")
    private Long id;

    @Schema(description = "Masked card number for security", example = "************ 3456")
    private String maskedCardNumber;

    @Schema(description = "Name of card holder", example = "IVAN PETROV")
    private String cardHolderName;

    @Schema(description = "Card expiry date", example = "2025-12-31")
    private LocalDate expiryDate;

    @Schema(description = "Current card status", example = "ACTIVATED", required = true, allowableValues = {"ACTIVATED", "BLOCKED", "EXPIRED", "BLOCK_REQUESTED"})
    private Status status;

    @Schema(description = "Current card balance", example = "1500.75")
    private BigDecimal balance;

    @Schema(description = "ID of user who owns the card", example = "1")
    private Long userId;

    public CardDto() {
    }

    public CardDto(Long id, String cardNumber, String cardHolderName, LocalDate expiryDate,
                          Status status, BigDecimal balance, Long userId) {
        this.id = id;
        this.maskedCardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryDate = expiryDate;
        this.status = status;
        this.balance = balance;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String cardNumber) {
        this.maskedCardNumber = cardNumber;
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