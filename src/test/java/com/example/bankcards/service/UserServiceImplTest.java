package com.example.bankcards.service;

import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.mapper.UserMapper;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.UserJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock
    private UserJPARepository userJPARepository;

    @InjectMocks
    private UserServiceImpl userService;

    private NewUserRequest newUserRequest;
    private UpdateUserRequest updateUserRequest;
    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        newUserRequest = new NewUserRequest();
        newUserRequest.setName("Ivan Petrov");
        newUserRequest.setEmail("ivan@example.com");
        newUserRequest.setPassword("SecurePassword123!");

        updateUserRequest = new UpdateUserRequest();
        updateUserRequest.setId(1L);
        updateUserRequest.setName("Updated Name");
        updateUserRequest.setEmail("updated@example.com");

        user = new User();
        user.setId(1L);
        user.setName("Ivan Petrov");
        user.setEmail("ivan@example.com");

        userDto = new UserDto();
        userDto.setId(1L);
        userDto.setName("Ivan Petrov");
        userDto.setEmail("ivan@example.com");
    }

    @Nested
    @DisplayName("saveUser")
    class SaveUserTests {
        @Test
        @DisplayName("Should save user successfully")
        void saveUser_WithValidData_ReturnsUserDto() {
            when(userJPARepository.save(any(User.class))).thenReturn(user);

            try (var mockedMapper = mockStatic(UserMapper.class)) {
                mockedMapper.when(() -> UserMapper.toModelFromNew(newUserRequest)).thenReturn(user);
                mockedMapper.when(() -> UserMapper.toDto(user)).thenReturn(userDto);

                UserDto result = userService.saveUser(newUserRequest);

                assertNotNull(result);
                assertEquals(1L, result.getId());
                assertEquals("Ivan Petrov", result.getName());
                verify(userJPARepository).save(any(User.class));
            }
        }
    }

    @Nested
    @DisplayName("getAllUsers")
    class GetAllUsersTests {
        @Test
        @DisplayName("Should return all users successfully")
        void getAllUsers_WithUsers_ReturnsUserList() {
            List<User> users = Arrays.asList(user);
            when(userJPARepository.findAllUsers()).thenReturn(Optional.of(users));

            try (var mockedMapper = mockStatic(UserMapper.class)) {
                mockedMapper.when(() -> UserMapper.toDto(user)).thenReturn(userDto);

                List<UserDto> result = userService.getAllUsers();

                assertNotNull(result);
                assertEquals(1, result.size());
                assertEquals(1L, result.get(0).getId());
                verify(userJPARepository).findAllUsers();
            }
        }

        @Test
        @DisplayName("Should throw exception when no users found")
        void getAllUsers_WhenNoUsers_ThrowsException() {
            when(userJPARepository.findAllUsers()).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                userService.getAllUsers();
            });

            verify(userJPARepository).findAllUsers();
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserByIdTests {
        @Test
        @DisplayName("Should return user by ID successfully")
        void getUserById_WithValidId_ReturnsUserDto() {
            when(userJPARepository.findById(1L)).thenReturn(Optional.of(user));

            try (var mockedMapper = mockStatic(UserMapper.class)) {
                mockedMapper.when(() -> UserMapper.toDto(user)).thenReturn(userDto);

                UserDto result = userService.getUserById(1L);

                assertNotNull(result);
                assertEquals(1L, result.getId());
                verify(userJPARepository).findById(1L);
            }
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void getUserById_WhenUserNotFound_ThrowsException() {
            when(userJPARepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> {
                userService.getUserById(1L);
            });

            verify(userJPARepository).findById(1L);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {
        @Test
        @DisplayName("Should update user successfully when email is unique")
        void update_WithValidData_ReturnsUpdatedUser() {
            List<User> users = Arrays.asList(user);

            when(userJPARepository.existsById(1L)).thenReturn(true);
            when(userJPARepository.findAllUsers()).thenReturn(Optional.of(users));
            when(userJPARepository.save(any(User.class))).thenReturn(user);

            try (var mockedMapper = mockStatic(UserMapper.class)) {
                mockedMapper.when(() -> UserMapper.toModelFromUpdate(updateUserRequest)).thenReturn(user);
                mockedMapper.when(() -> UserMapper.toDto(user)).thenReturn(userDto);

                UserDto result = userService.update(updateUserRequest);

                assertNotNull(result);
                assertEquals(1L, result.getId());
                verify(userJPARepository).existsById(1L);
                verify(userJPARepository).findAllUsers();
                verify(userJPARepository).save(any(User.class));
            }
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void update_WhenUserNotFound_ThrowsException() {
            when(userJPARepository.existsById(1L)).thenReturn(false);

            assertThrows(NotFoundException.class, () -> {
                userService.update(updateUserRequest);
            });

            verify(userJPARepository).existsById(1L);
            verify(userJPARepository, never()).findAllUsers();
            verify(userJPARepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when email already used by another user")
        void update_WhenEmailAlreadyUsed_ThrowsException() {
            User anotherUser = new User();
            anotherUser.setId(2L);
            anotherUser.setEmail("updated@example.com");

            List<User> users = Arrays.asList(anotherUser);

            when(userJPARepository.existsById(1L)).thenReturn(true);
            when(userJPARepository.findAllUsers()).thenReturn(Optional.of(users));

            assertThrows(ValidationException.class, () -> {
                userService.update(updateUserRequest);
            });

            verify(userJPARepository).existsById(1L);
            verify(userJPARepository).findAllUsers();
            verify(userJPARepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should allow update when email is same for same user")
        void update_WhenSameEmailForSameUser_ReturnsUpdatedUser() {
            User sameUser = new User();
            sameUser.setId(1L);
            sameUser.setEmail("updated@example.com");

            List<User> users = Arrays.asList(sameUser);

            when(userJPARepository.existsById(1L)).thenReturn(true);
            when(userJPARepository.findAllUsers()).thenReturn(Optional.of(users));
            when(userJPARepository.save(any(User.class))).thenReturn(user);

            try (var mockedMapper = mockStatic(UserMapper.class)) {
                mockedMapper.when(() -> UserMapper.toModelFromUpdate(updateUserRequest)).thenReturn(user);
                mockedMapper.when(() -> UserMapper.toDto(user)).thenReturn(userDto);

                UserDto result = userService.update(updateUserRequest);

                assertNotNull(result);

                verify(userJPARepository).save(any(User.class));
            }
        }
    }

    @Nested
    @DisplayName("remove")
    class RemoveTests {
        @Test
        @DisplayName("Should remove user successfully")
        void remove_WithValidId_DeletesUser() {
            when(userJPARepository.existsById(1L)).thenReturn(true);
            doNothing().when(userJPARepository).deleteById(1L);

            userService.remove(1L);

            verify(userJPARepository).existsById(1L);
            verify(userJPARepository).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void remove_WhenUserNotFound_ThrowsException() {
            when(userJPARepository.existsById(1L)).thenReturn(false);

            assertThrows(NotFoundException.class, () -> {
                userService.remove(1L);
            });

            verify(userJPARepository).existsById(1L);
            verify(userJPARepository, never()).deleteById(anyLong());
        }
    }
}