package com.example.redissonlockdemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateOrderRequest(
        @Min(1) long userId,
        @NotBlank String orderNo,
        @NotNull @DecimalMin("0.01") BigDecimal amount
) {
}
