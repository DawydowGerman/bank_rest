package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardDto;
import com.example.bankcards.dto.card.NewCardRequest;
import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.service.CardServiceImpl;
import com.example.bankcards.service.UserServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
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
class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private CardServiceImpl cardService;

    @InjectMocks
    private AdminController adminController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminController).build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("POST /admin/users")
    class SaveUserTests {
        @Test
        @DisplayName("Should create user successfully")
        void saveUser_WithValidData_ReturnsCreatedUser() throws Exception {
            NewUserRequest newUserRequest = new NewUserRequest();
            newUserRequest.setName("Ivan Petrov");
            newUserRequest.setEmail("ivan@example.com");
            newUserRequest.setPassword("SecurePassword123!");

            UserDto userDto = new UserDto();
            userDto.setId(1L);
            userDto.setName("Ivan Petrov");
            userDto.setEmail("ivan@example.com");

            when(userService.saveUser(any(NewUserRequest.class)))
                    .thenReturn(userDto);

            mockMvc.perform(post("/admin/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(newUserRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("Ivan Petrov"))
                    .andExpect(jsonPath("$.email").value("ivan@example.com"));

            verify(userService).saveUser(any(NewUserRequest.class));
        }
    }

    @Nested
    @DisplayName("POST /admin/cards")
    class SaveCardTests {
        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(adminController).build();
            objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        }

        @Test
        @DisplayName("Should create card successfully")
        void saveCard_WithValidData_ReturnsCreatedCard() throws Exception {
            NewCardRequest newCardRequest = new NewCardRequest();
            newCardRequest.setUserId(1L);
            newCardRequest.setBalance(new BigDecimal("1000.00"));
            newCardRequest.setCardNumber("1234 5678 9012 3456");
            newCardRequest.setCardHolderName("Ivan Petrov");
            newCardRequest.setStatus(Status.ACTIVATED);
            newCardRequest.setExpiryDate(java.time.LocalDate.now().plusYears(5));

            CardDto cardDto = new CardDto();
            cardDto.setId(1L);
            cardDto.setMaskedCardNumber("1234567890123456");
            cardDto.setBalance(new BigDecimal("1000.00"));

            when(cardService.saveCard(any(NewCardRequest.class)))
                    .thenReturn(cardDto);

            mockMvc.perform(post("/admin/cards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(newCardRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.maskedCardNumber").value("1234567890123456"))
                    .andExpect(jsonPath("$.balance").value(1000.00));

            verify(cardService).saveCard(any(NewCardRequest.class));
        }
    }

    @Nested
    @DisplayName("GET /admin/users")
    class GetAllUsersTests {

        @Test
        @DisplayName("Should return all users successfully")
        void getAllUsers_ReturnsUserList() throws Exception {
            UserDto user1 = new UserDto();
            user1.setId(1L);
            user1.setName("User One");
            user1.setEmail("user1@example.com");

            UserDto user2 = new UserDto();
            user2.setId(2L);
            user2.setName("User Two");
            user2.setEmail("user2@example.com");

            List<UserDto> users = Arrays.asList(user1, user2);

            when(userService.getAllUsers())
                    .thenReturn(users);

            mockMvc.perform(get("/admin/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].name").value("User One"))
                    .andExpect(jsonPath("$[1].id").value(2L))
                    .andExpect(jsonPath("$[1].name").value("User Two"));

            verify(userService).getAllUsers();
        }
    }

    @Nested
    @DisplayName("GET /admin/users/{userId}")
    class GetUserByIdTests {

        @Test
        @DisplayName("Should return user by ID successfully")
        void getUserById_WithValidId_ReturnsUser() throws Exception {
            UserDto userDto = new UserDto();
            userDto.setId(1L);
            userDto.setName("Ivan Petrov");
            userDto.setEmail("ivan@example.com");

            when(userService.getUserById(1L))
                    .thenReturn(userDto);

            mockMvc.perform(get("/admin/users/{userId}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("Ivan Petrov"))
                    .andExpect(jsonPath("$.email").value("ivan@example.com"));

            verify(userService).getUserById(1L);
        }
    }

    @Nested
    @DisplayName("GET /admin/cards")
    class GetAllCardsTests {

        @Test
        @DisplayName("Should return all cards successfully")
        void getAllCards_ReturnsCardList() throws Exception {
            CardDto card1 = new CardDto();
            card1.setId(1L);
            card1.setMaskedCardNumber("1234567890123456");
            card1.setBalance(new BigDecimal("1000.00"));

            CardDto card2 = new CardDto();
            card2.setId(2L);
            card2.setMaskedCardNumber("6543210987654321");
            card2.setBalance(new BigDecimal("500.00"));

            List<CardDto> cards = Arrays.asList(card1, card2);

            when(cardService.getAllCards())
                    .thenReturn(cards);

            mockMvc.perform(get("/admin/cards"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].maskedCardNumber").value("1234567890123456"))
                    .andExpect(jsonPath("$[1].id").value(2L))
                    .andExpect(jsonPath("$[1].maskedCardNumber").value("6543210987654321"));

            verify(cardService).getAllCards();
        }
    }

    @Nested
    @DisplayName("PATCH /admin/users")
    class UpdateUserTests {
        @Test
        @DisplayName("Should update user successfully")
        void updateUser_WithValidData_ReturnsUpdatedUser() throws Exception {
            UpdateUserRequest updateRequest = new UpdateUserRequest();
            updateRequest.setId(1L);
            updateRequest.setName("Updated Name");
            updateRequest.setEmail("updated@example.com");

            UserDto userDto = new UserDto();
            userDto.setId(1L);
            userDto.setName("Updated Name");
            userDto.setEmail("updated@example.com");

            when(userService.update(any(UpdateUserRequest.class)))
                    .thenReturn(userDto);

            mockMvc.perform(patch("/admin/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("Updated Name"))
                    .andExpect(jsonPath("$.email").value("updated@example.com"));

            verify(userService).update(any(UpdateUserRequest.class));
        }
    }

    @Nested
    @DisplayName("PATCH /admin/cards/block/{cardId}")
    class BlockCardTests {

        @Test
        @DisplayName("Should block card successfully")
        void blockCard_WithValidId_ReturnsBlockedCard() throws Exception {
            CardDto cardDto = new CardDto();
            cardDto.setId(1L);
            cardDto.setMaskedCardNumber("1234567890123456");
            cardDto.setStatus(Status.BLOCKED);

            when(cardService.blockCard(1L))
                    .thenReturn(cardDto);

            mockMvc.perform(patch("/admin/cards/block/{cardId}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.maskedCardNumber").value("1234567890123456"))
                    .andExpect(jsonPath("$.status").value("BLOCKED"));

            verify(cardService).blockCard(1L);
        }
    }

    @Nested
    @DisplayName("PATCH /admin/cards/activate/{cardId}")
    class ActivateCardTests {
        @Test
        @DisplayName("Should activate card successfully")
        void activateCard_WithValidId_ReturnsActivatedCard() throws Exception {
            CardDto cardDto = new CardDto();
            cardDto.setId(1L);
            cardDto.setMaskedCardNumber("1234567890123456");
            cardDto.setStatus(Status.ACTIVATED);

            when(cardService.activateCard(1L))
                    .thenReturn(cardDto);

            mockMvc.perform(patch("/admin/cards/activate/{cardId}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.maskedCardNumber").value("1234567890123456"))
                    .andExpect(jsonPath("$.status").value("ACTIVATED"));

            verify(cardService).activateCard(1L);
        }
    }

    @Nested
    @DisplayName("DELETE /admin/users/{userId}")
    class RemoveUserTests {

        @Test
        @DisplayName("Should delete user successfully")
        void removeUser_WithValidId_ReturnsNoContent() throws Exception {
            doNothing().when(userService).remove(1L);

            mockMvc.perform(delete("/admin/users/{userId}", 1L))
                    .andExpect(status().isNoContent());

            verify(userService).remove(1L);
        }
    }

    @Nested
    @DisplayName("DELETE /admin/cards/{cardId}")
    class RemoveCardTests {

        @Test
        @DisplayName("Should delete card successfully")
        void removeCard_WithValidId_ReturnsNoContent() throws Exception {
            doNothing().when(cardService).remove(1L);

            mockMvc.perform(delete("/admin/cards/{cardId}", 1L))
                    .andExpect(status().isNoContent());

            verify(cardService).remove(1L);
        }
    }


}
