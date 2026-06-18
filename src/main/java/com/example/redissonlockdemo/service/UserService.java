package com.example.redissonlockdemo.service;

import com.example.redissonlockdemo.dto.CreateUserRequest;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.exception.BusinessException;
import com.example.redissonlockdemo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public long create(CreateUserRequest request) {
        return userRepository.create(request.username(), request.balance(), request.stock());
    }

    public UserDto get(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("user not found: " + id));
    }
}
