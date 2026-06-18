package com.example.redissonlockdemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateUserRequest(
        @NotBlank String username,
        @NotNull @DecimalMin("0.00") BigDecimal balance,
        @Min(0) int stock
) {
}
