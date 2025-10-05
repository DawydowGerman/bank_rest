package com.example.bankcards.service;

import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.exception.DuplicateEntityException;
import com.example.bankcards.util.CardEncryptionService;
import jakarta.transaction.Transactional;
import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.mapper.CardMapper;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardJPARepository;
import com.example.bankcards.repository.UserJPARepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CardServiceImpl implements CardService {
    private final CardJPARepository cardJPARepository;
    private final UserJPARepository userJPARepository;
    private final CardEncryptionService encryptionService;

    @Autowired
    public CardServiceImpl(CardJPARepository cardJPARepository, UserJPARepository userJPARepository, CardEncryptionService encryptionService) {
        this.cardJPARepository = cardJPARepository;
        this.userJPARepository = userJPARepository;
        this.encryptionService = encryptionService;
    }

    public CardDto saveCard(NewCardRequest newCardRequest) {
        User user = userJPARepository.findById(newCardRequest.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found with id: " + newCardRequest.getUserId()));
        if (cardJPARepository.existsByCardNumber(newCardRequest.getCardNumber())) {
            throw new DuplicateEntityException("Card with number " + newCardRequest.getCardNumber() + " already exists");
        }
        Card card = CardMapper.toModel(newCardRequest);
        String encryptedCardNumber = encryptionService.encryptCardNumber(newCardRequest.getCardNumber());
        card.setCardNumber(encryptedCardNumber);
        card.setLastFourDigits(encryptionService.getLastFourDigits(newCardRequest.getCardNumber()));
        card.setUser(user);
        user.addCard(card);
        Card savedCard = cardJPARepository.save(card);
        return CardMapper.toDto(savedCard);
    }

    public List<CardDto> getAllCards() {
        return cardJPARepository.getAllCards()
                .orElseThrow(() -> new NotFoundException("The list of cards is empty."))
                .stream()
                .map(card -> CardMapper.toDto(card))
                .collect(Collectors.toList());
    }

    public List<CardDto> getAllCardsByUserId(Long userId, Integer from, Integer size) {
        return cardJPARepository.getAllCardsByUserId(userId, from, size)
                .orElseThrow(() -> new NotFoundException("User with " + userId + " has no cards."))
                .stream()
                .map(card -> CardMapper.toDto(card))
                .collect(Collectors.toList());
    }

    public BigDecimal getBalanceByCardNumber(String cardNumber) {
        return cardJPARepository.getBalanceByCardNumber(cardNumber)
                .orElseThrow(() -> new NotFoundException("The card with card number " + cardNumber + " doesn't exist."));
    }

    @Transactional
    public CardDto blockCard(Long cardId) {
        Card card = cardJPARepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found card with id: " + cardId));
        card.setStatus(Status.BLOCKED);
        Card savedCard = cardJPARepository.save(card);
        return CardMapper.toDto(savedCard);
    }

    @Transactional
    public CardDto activateCard(Long cardId) {
        Card card = cardJPARepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found with id: " + cardId));
        card.setStatus(Status.ACTIVATED);
        Card savedCard = cardJPARepository.save(card);
        return CardMapper.toDto(savedCard);
    }

    @Transactional
    public CardDto requestToBlockCard(String cardNumber) {
        Card card = cardJPARepository.getByCardNumber(cardNumber)
                .orElseThrow(() -> new NotFoundException("Card not found with card number: " + cardNumber));
        card.setStatus(Status.BLOCK_REQUESTED);
        Card savedCard = cardJPARepository.save(card);
        return CardMapper.toDto(savedCard);
    }

    @Transactional
    public boolean transferMoney(String fromCardNumber, String toCardNumber, BigDecimal amount) {
        int updatedRows = cardJPARepository.transferBalance(fromCardNumber, toCardNumber, amount);
        return updatedRows == 2;
    }

    @Transactional
    public void remove(Long cardId) {
        Card card = cardJPARepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found with id: " + cardId));
        cardJPARepository.deleteById(cardId);
    }
}