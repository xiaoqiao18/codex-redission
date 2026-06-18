package com.example.redissonlockdemo.controller;

import com.example.redissonlockdemo.dto.ApiResponse;
import com.example.redissonlockdemo.dto.CreateUserRequest;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.ok(userService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> get(@PathVariable long id) {
        return ApiResponse.ok(userService.get(id));
    }
}
