package com.example.bankcards.controller;

import com.example.bankcards.service.CardServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    private MockMvc mockMvc;

    @Mock
    private CardServiceImpl cardService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("GET /user/cards/{userId}")
    class GetAllCardsByUserIdTests {
        @Test
        @DisplayName("Should return user cards successfully")
        void getAllCardsByUserId_WithValidUser_ReturnsCards() throws Exception {
            CardDto card1 = new CardDto();
            card1.setCardNumber("1234567890123456");
            card1.setBalance(new BigDecimal("1000.00"));

            CardDto card2 = new CardDto();
            card2.setCardNumber("6543210987654321");
            card2.setBalance(new BigDecimal("500.00"));

            List<CardDto> mockCards = Arrays.asList(card1, card2);

            when(cardService.getAllCardsByUserId(anyLong(), anyInt(), anyInt()))
                    .thenReturn((List) mockCards);

            mockMvc.perform(get("/user/cards/{userId}", 1L)
                            .param("from", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].cardNumber").value("1234567890123456"))
                    .andExpect(jsonPath("$[0].balance").value(1000.00))
                    .andExpect(jsonPath("$[1].cardNumber").value("6543210987654321"))
                    .andExpect(jsonPath("$[1].balance").value(500.00));

            verify(cardService).getAllCardsByUserId(1L, 0, 10);
        }

        @Test
        @DisplayName("Should use default pagination when no parameters provided")
        void getAllCardsByUserId_WithDefaultPagination_ReturnsCards() throws Exception {
            when(cardService.getAllCardsByUserId(anyLong(), anyInt(), anyInt()))
                    .thenReturn(List.of());

            mockMvc.perform(get("/user/cards/{userId}", 1L))
                    .andExpect(status().isOk());

            verify(cardService).getAllCardsByUserId(1L, 0, 10);
        }
    }

    @Nested
    @DisplayName("GET /user/cards/balance/{cardNumber}")
    class GetBalanceByCardNumberTests {

        @Test
        @DisplayName("Should return card balance successfully")
        void getBalanceByCardNumber_WithValidCard_ReturnsBalance() throws Exception {
            when(cardService.getBalanceByCardNumber(anyString()))
                    .thenReturn(new BigDecimal("1500.5"));

            mockMvc.perform(get("/user/cards/balance/{cardNumber}", "1234567890123456"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("1500.5"));

            verify(cardService).getBalanceByCardNumber("1234567890123456");
        }

        @Test
        @DisplayName("Should return zero balance for empty card")
        void getBalanceByCardNumber_WithZeroBalance_ReturnsZero() throws Exception {
            when(cardService.getBalanceByCardNumber(anyString()))
                    .thenReturn(BigDecimal.ZERO);

            mockMvc.perform(get("/user/cards/balance/{cardNumber}", "1234567890123456"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("0"));

            verify(cardService).getBalanceByCardNumber("1234567890123456");
        }
    }

    @Nested
    @DisplayName("PATCH /user/cards/block/{cardNumber}")
    class RequestToBlockCardTests {

        @Test
        @DisplayName("Should block card successfully")
        void requestToBlockCard_WithValidCard_ReturnsCardDto() throws Exception {
            when(cardService.requestToBlockCard(anyString()))
                    .thenReturn(null);

            mockMvc.perform(patch("/user/cards/block/{cardNumber}", "1234567890123456"))
                    .andExpect(status().isOk());

            verify(cardService).requestToBlockCard("1234567890123456");
        }
    }

    @Nested
    @DisplayName("PATCH /user/cards/transfer/{fromCardId}/{toCardId}")
    class TransferMoneyTests {
        @Test
        @DisplayName("Should transfer money successfully")
        void transferMoney_WithValidTransfer_ReturnsTrue() throws Exception {
            when(cardService.transferMoney(anyString(), anyString(), any(BigDecimal.class)))
                    .thenReturn(true);

            mockMvc.perform(patch("/user/cards/transfer/{fromCardId}/{toCardId}",
                            "1234567890123456", "6543210987654321")
                            .param("amount", "100.50"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("true"));

            verify(cardService).transferMoney("1234567890123456", "6543210987654321", new BigDecimal("100.50"));
        }

        @Test
        @DisplayName("Should return false when transfer fails")
        void transferMoney_WhenTransferFails_ReturnsFalse() throws Exception {
            when(cardService.transferMoney(anyString(), anyString(), any(BigDecimal.class)))
                    .thenReturn(false);

            mockMvc.perform(patch("/user/cards/transfer/{fromCardId}/{toCardId}",
                            "1234567890123456", "6543210987654321")
                            .param("amount", "1000.00"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("false"));

            verify(cardService).transferMoney("1234567890123456", "6543210987654321", new BigDecimal("1000.00"));
        }

        @Test
        @DisplayName("Should handle transfer with large amount")
        void transferMoney_WithLargeAmount_ProcessesTransfer() throws Exception {
            when(cardService.transferMoney(anyString(), anyString(), any(BigDecimal.class)))
                    .thenReturn(true);

            mockMvc.perform(patch("/user/cards/transfer/{fromCardId}/{toCardId}",
                            "1234567890123456", "6543210987654321")
                            .param("amount", "999999.99"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("true"));

            verify(cardService).transferMoney("1234567890123456", "6543210987654321", new BigDecimal("999999.99"));
        }
    }

    static class CardDto {
        private String cardNumber;
        private BigDecimal balance;
        private boolean blocked;

        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public boolean isBlocked() { return blocked; }
        public void setBlocked(boolean blocked) { this.blocked = blocked; }
    }
}