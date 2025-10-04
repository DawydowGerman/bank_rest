package com.example.bankcards.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

@Service
public class CardEncryptionService {
    private final TextEncryptor textEncryptor;
    private static final String CARD_MASK = "**** **** **** ";

    public CardEncryptionService(@Value("${app.encryption.key:defaultEncryptionKey}") String encryptionKey) {
        Encryptors.text(encryptionKey, "deadbeef");
        this.textEncryptor = Encryptors.delux(encryptionKey, "deadbeef");
    }

    public String encryptCardNumber(String cardNumber) {
        return textEncryptor.encrypt(cardNumber);
    }

    public String decryptCardNumber(String encryptedCardNumber) {
        return textEncryptor.decrypt(encryptedCardNumber);
    }

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "**** **** **** ****";
        }
        return CARD_MASK + cardNumber.substring(cardNumber.length() - 4);
    }

    public String getLastFourDigits(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "";
        }
        return cardNumber.substring(cardNumber.length() - 4);
    }
}