package com.example.bankcards.service;

import com.example.bankcards.dto.user.NewUserRequest;
import com.example.bankcards.dto.user.UpdateUserRequest;
import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.mapper.UserMapper;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.bankcards.repository.UserJPARepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserJPARepository userJPARepository;

    @Autowired
    public UserServiceImpl(UserJPARepository userJPARepository) {
        this.userJPARepository = userJPARepository;
    }

    @Transactional
    public UserDto saveUser(NewUserRequest newUserRequest) {
        User user = UserMapper.toModelFromNew(newUserRequest);
        user = userJPARepository.save(user);
        return UserMapper.toDto(user);
    }

    public List<UserDto> getAllUsers() {
        return userJPARepository.findAllUsers()
                .orElseThrow(() -> new NotFoundException("The list of users is empty."))
                .stream()
                .map(user -> UserMapper.toDto(user))
                .collect(Collectors.toList());
    }

    public UserDto getUserById(Long userId) {
        return userJPARepository.findById(userId)
                .map(UserMapper::toDto)
                .orElseThrow(() -> new NotFoundException("User with Id " + userId + " lacks."));
    }

    @Transactional
    public UserDto update(UpdateUserRequest userDto) {
        if (!userJPARepository.existsById(userDto.getId())) throw new NotFoundException("The user is absent");
        userJPARepository.findAllUsers()
                .orElseThrow(() -> new NotFoundException("The list of users is empty."))
                .stream()
                .filter(user0 ->
                        !user0.getId().equals(userDto.getId()) &&
                                user0.getEmail().equals(userDto.getEmail()))
                .findFirst()
                .ifPresent(user0 -> {
                    throw new ValidationException("This email already used");
                });
        User user = UserMapper.toModelFromUpdate(userDto);
        user = userJPARepository.save(user);
        return UserMapper.toDto(user);
    }

    @Transactional
    public void remove(Long id) {
        if (!userJPARepository.existsById(id)) throw new NotFoundException("User with id = " + id + " not found.");
        userJPARepository.deleteById(id);
    }
}