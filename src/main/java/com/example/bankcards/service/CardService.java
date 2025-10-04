package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {
    CardDto saveCard(NewCardRequest newCardRequest);

    List<CardDto> getAllCards();

    List<CardDto> getAllCardsByUserId(Long userId, Integer from, Integer size);

    BigDecimal getBalanceByCardNumber(String cardNumber);

    CardDto blockCard(Long cardId);

    CardDto activateCard(Long cardId);

    CardDto requestToBlockCard(String cardNumber);

    boolean transferMoney(String fromCardNumber, String toCardNumber, BigDecimal amount);

    void remove(Long cardId);
}