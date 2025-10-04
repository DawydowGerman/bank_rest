package com.example.bankcards.entity.mapper;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.enums.Status;

import java.math.BigDecimal;

public class CardMapper {
    public static Card toModel(NewCardRequest newCardRequest) {
        return new Card(
                newCardRequest.getCardHolderName(),
                newCardRequest.getExpiryDate(),
                newCardRequest.getStatus() != null ? newCardRequest.getStatus() : Status.BLOCKED,
                newCardRequest.getBalance() != null ? newCardRequest.getBalance() : BigDecimal.ZERO
        );
    }

    public static CardDto toDto(Card card) {
        return new CardDto(
                card.getId(),
                "**** **** **** " + card.getLastFourDigits(),
                card.getCardHolderName(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getBalance(),
                card.getUser().getId()
        );
    }
}