package com.example.bankcards.service;

import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;

import java.util.List;

public interface UserService {
    UserDto saveUser(NewUserRequest newUserRequest);

    List<UserDto> getAllUsers();

    UserDto getUserById(Long userId);

    UserDto update(UpdateUserRequest userDto);

    void remove(Long id);
}