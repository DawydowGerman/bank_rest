package com.example.bankcards.entity.mapper;

import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.entity.User;

public class UserMapper {
    public static User toModelFromNew(NewUserRequest newUserRequest) {
        return new User(
                newUserRequest.getEmail(),
                newUserRequest.getName(),
                newUserRequest.getPassword()
        );
    }

    public static User toModelFromUpdate(UpdateUserRequest updateUserRequest) {
        return new User(
                updateUserRequest.getId(),
                updateUserRequest.getEmail(),
                updateUserRequest.getName()
        );
    }

    public static UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }
}
