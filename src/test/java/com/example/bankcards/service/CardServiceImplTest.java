package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.entity.mapper.CardMapper;
import com.example.bankcards.exception.DuplicateEntityException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardJPARepository;
import com.example.bankcards.repository.UserJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.bankcards.util.CardEncryptionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {
    @Mock
    private CardJPARepository cardJPARepository;

    @Mock
    private UserJPARepository userJPARepository;

    @Mock
    private CardEncryptionService encryptionService;

    @InjectMocks
    private CardServiceImpl cardService;

    private NewCardRequest newCardRequest;
    private User user;
    private Card card;
    private CardDto cardDto;

    @BeforeEach
    void setUp() {
        newCardRequest = new NewCardRequest();
        newCardRequest.setUserId(1L);
        newCardRequest.setCardNumber("1234567890123456789");
        newCardRequest.setCardHolderName("Ivan Petrov");
        newCardRequest.setBalance(new BigDecimal("1000.00"));
        newCardRequest.setStatus(Status.ACTIVATED);
        newCardRequest.setExpiryDate(LocalDate.now().plusYears(5));

        user = new User();
        user.setId(1L);
        user.setName("Ivan Petrov");
        user.setEmail("ivan@example.com");

        card = new Card();
        card.setId(1L);
        card.setCardNumber("encrypted-card-number");
        card.setLastFourDigits("6789");
        card.setBalance(new BigDecimal("1000.00"));
        card.setStatus(Status.ACTIVATED);
        card.setUser(user);

        cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setMaskedCardNumber("***************6789");
        cardDto.setBalance(new BigDecimal("1000.00"));
        cardDto.setStatus(Status.ACTIVATED);
    }

    @Nested
    @DisplayName("saveCard")
    class SaveCardTests {
        @Test
        @DisplayName("Should save card successfully when user exists and card number is unique")
        void saveCard_WithValidData_ReturnsCardDto() {
            when(userJPARepository.findById(1L)).thenReturn(Optional.of(user));
            when(cardJPARepository.existsByCardNumber("1234567890123456789")).thenReturn(false);
            when(encryptionService.encryptCardNumber("1234567890123456789")).thenReturn("encrypted-card-number");
            when(encryptionService.getLastFourDigits("1234567890123456789")).thenReturn("6789");
            when(cardJPARepository.save(any(Card.class))).thenReturn(card);

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toModel(newCardRequest)).thenReturn(card);
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                CardDto result = cardService.saveCard(newCardRequest);

                assertNotNull(result);
                assertEquals(1L, result.getId());
                assertEquals("***************6789", result.getMaskedCardNumber());
                verify(userJPARepository).findById(1L);
                verify(cardJPARepository).existsByCardNumber("1234567890123456789");
                verify(encryptionService).encryptCardNumber("1234567890123456789");
                verify(encryptionService).getLastFourDigits("1234567890123456789");
                verify(cardJPARepository).save(any(Card.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void saveCard_WhenUserNotFound_ThrowsException() {
            when(userJPARepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.saveCard(newCardRequest);
            });

            verify(userJPARepository).findById(1L);
            verify(cardJPARepository, never()).existsByCardNumber(anyString());
            verify(cardJPARepository, never()).save(any(Card.class));
        }

        @Test
        @DisplayName("Should throw exception when card number already exists")
        void saveCard_WhenCardNumberExists_ThrowsException() {
            when(userJPARepository.findById(1L)).thenReturn(Optional.of(user));
            when(cardJPARepository.existsByCardNumber("1234567890123456789")).thenReturn(true);

            assertThrows(DuplicateEntityException.class, () -> {
                cardService.saveCard(newCardRequest);
            });

            verify(userJPARepository).findById(1L);
            verify(cardJPARepository).existsByCardNumber("1234567890123456789");
            verify(cardJPARepository, never()).save(any(Card.class));
        }
    }

    @Nested
    @DisplayName("getAllCards")
    class GetAllCardsTests {

        @Test
        @DisplayName("Should return all cards successfully")
        void getAllCards_WithCards_ReturnsCardList() {
            List<Card> cards = Arrays.asList(card);
            when(cardJPARepository.getAllCards()).thenReturn(Optional.of(cards));

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                List<CardDto> result = cardService.getAllCards();

                assertNotNull(result);
                assertEquals(1, result.size());
                assertEquals(1L, result.get(0).getId());
                verify(cardJPARepository).getAllCards();
            }
        }

        @Test
        @DisplayName("Should throw exception when no cards found")
        void getAllCards_WhenNoCards_ThrowsException() {
            when(cardJPARepository.getAllCards()).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.getAllCards();
            });

            verify(cardJPARepository).getAllCards();
        }
    }

    @Nested
    @DisplayName("getAllCardsByUserId")
    class GetAllCardsByUserIdTests {
        @Test
        @DisplayName("Should return user cards successfully")
        void getAllCardsByUserId_WithValidUser_ReturnsCardList() {
            List<Card> cards = Arrays.asList(card);
            when(cardJPARepository.getAllCardsByUserId(1L, 0, 10)).thenReturn(Optional.of(cards));

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                List<CardDto> result = cardService.getAllCardsByUserId(1L, 0, 10);

                assertNotNull(result);
                assertEquals(1, result.size());
                verify(cardJPARepository).getAllCardsByUserId(1L, 0, 10);
            }
        }

        @Test
        @DisplayName("Should throw exception when user has no cards")
        void getAllCardsByUserId_WhenNoCards_ThrowsException() {
            when(cardJPARepository.getAllCardsByUserId(1L, 0, 10)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.getAllCardsByUserId(1L, 0, 10);
            });

            verify(cardJPARepository).getAllCardsByUserId(1L, 0, 10);
        }
    }

    @Nested
    @DisplayName("getBalanceByCardNumber")
    class GetBalanceByCardNumberTests {
        @Test
        @DisplayName("Should return card balance successfully")
        void getBalanceByCardNumber_WithValidCard_ReturnsBalance() {
            when(cardJPARepository.getBalanceByCardNumber("1234567890123456789"))
                    .thenReturn(Optional.of(new BigDecimal("1500.50")));

            BigDecimal result = cardService.getBalanceByCardNumber("1234567890123456789");

            assertEquals(new BigDecimal("1500.50"), result);
            verify(cardJPARepository).getBalanceByCardNumber("1234567890123456789");
        }

        @Test
        @DisplayName("Should throw exception when card not found")
        void getBalanceByCardNumber_WhenCardNotFound_ThrowsException() {
            when(cardJPARepository.getBalanceByCardNumber("1234567890123456789"))
                    .thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.getBalanceByCardNumber("1234567890123456789");
            });

            verify(cardJPARepository).getBalanceByCardNumber("1234567890123456789");
        }
    }

    @Nested
    @DisplayName("blockCard")
    class BlockCardTests {
        @Test
        @DisplayName("Should block card successfully")
        void blockCard_WithValidId_ReturnsBlockedCard() {
            when(cardJPARepository.findById(1L)).thenReturn(Optional.of(card));
            when(cardJPARepository.save(card)).thenReturn(card);

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                CardDto result = cardService.blockCard(1L);

                assertNotNull(result);
                assertEquals(Status.BLOCKED, card.getStatus());
                verify(cardJPARepository).findById(1L);
                verify(cardJPARepository).save(card);
            }
        }

        @Test
        @DisplayName("Should throw exception when card not found")
        void blockCard_WhenCardNotFound_ThrowsException() {
            when(cardJPARepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.blockCard(1L);
            });

            verify(cardJPARepository).findById(1L);
            verify(cardJPARepository, never()).save(any(Card.class));
        }
    }

    @Nested
    @DisplayName("activateCard")
    class ActivateCardTests {
        @Test
        @DisplayName("Should activate card successfully")
        void activateCard_WithValidId_ReturnsActivatedCard() {
            when(cardJPARepository.findById(1L)).thenReturn(Optional.of(card));
            when(cardJPARepository.save(card)).thenReturn(card);

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                CardDto result = cardService.activateCard(1L);

                assertNotNull(result);
                assertEquals(Status.ACTIVATED, card.getStatus());
                verify(cardJPARepository).findById(1L);
                verify(cardJPARepository).save(card);
            }
        }
    }

    @Nested
    @DisplayName("requestToBlockCard")
    class RequestToBlockCardTests {
        @Test
        @DisplayName("Should request card block successfully")
        void requestToBlockCard_WithValidCardNumber_ReturnsCardDto() {
            when(cardJPARepository.getByCardNumber("1234567890123456789")).thenReturn(Optional.of(card));
            when(cardJPARepository.save(card)).thenReturn(card);

            try (var mockedMapper = mockStatic(CardMapper.class)) {
                mockedMapper.when(() -> CardMapper.toDto(card)).thenReturn(cardDto);

                CardDto result = cardService.requestToBlockCard("1234567890123456789");

                assertNotNull(result);
                assertEquals(Status.BLOCK_REQUESTED, card.getStatus());
                verify(cardJPARepository).getByCardNumber("1234567890123456789");
                verify(cardJPARepository).save(card);
            }
        }
    }

    @Nested
    @DisplayName("transferMoney")
    class TransferMoneyTests {
        @Test
        @DisplayName("Should transfer money successfully")
        void transferMoney_WithValidData_ReturnsTrue() {
            when(cardJPARepository.transferBalance("1234567890123456789", "9876543210987654321", new BigDecimal("100.00")))
                    .thenReturn(2);

            boolean result = cardService.transferMoney("1234567890123456789", "9876543210987654321", new BigDecimal("100.00"));

            assertTrue(result);
            verify(cardJPARepository).transferBalance("1234567890123456789", "9876543210987654321", new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("Should return false when transfer fails")
        void transferMoney_WhenTransferFails_ReturnsFalse() {
            when(cardJPARepository.transferBalance("1234567890123456789", "9876543210987654321", new BigDecimal("100.00")))
                    .thenReturn(1);

            boolean result = cardService.transferMoney("1234567890123456789", "9876543210987654321", new BigDecimal("100.00"));

            assertFalse(result);
            verify(cardJPARepository).transferBalance("1234567890123456789", "9876543210987654321", new BigDecimal("100.00"));
        }
    }

    @Nested
    @DisplayName("remove")
    class RemoveTests {
        @Test
        @DisplayName("Should remove card successfully")
        void remove_WithValidId_DeletesCard() {
            when(cardJPARepository.findById(1L)).thenReturn(Optional.of(card));
            doNothing().when(cardJPARepository).deleteById(1L);

            cardService.remove(1L);

            verify(cardJPARepository).findById(1L);
            verify(cardJPARepository).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw exception when card not found")
        void remove_WhenCardNotFound_ThrowsException() {
            when(cardJPARepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                cardService.remove(1L);
            });

            verify(cardJPARepository).findById(1L);
            verify(cardJPARepository, never()).deleteById(anyLong());
        }
    }
}