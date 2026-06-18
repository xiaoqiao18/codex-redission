package com.example.redissonlockdemo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserDto(
        long id,
        String username,
        BigDecimal balance,
        int stock,
        int version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
