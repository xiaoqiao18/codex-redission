package com.example.redissonlockdemo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDto(
        long id,
        long userId,
        String orderNo,
        BigDecimal amount,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
