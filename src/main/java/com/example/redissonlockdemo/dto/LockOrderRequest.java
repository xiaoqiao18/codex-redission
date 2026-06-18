package com.example.redissonlockdemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public record LockOrderRequest(
        @Min(1) long userId,
        @DecimalMin("0.01") BigDecimal amount,
        @Min(1) int quantity,
        @Min(0) long waitSeconds,
        @Min(1) long leaseSeconds,
        @Min(0) long simulateMillis
) {

    public BigDecimal safeAmount() {
        return amount == null ? BigDecimal.ONE : amount;
    }

    public int safeQuantity() {
        return quantity <= 0 ? 1 : quantity;
    }

    public long safeWaitSeconds() {
        return waitSeconds <= 0 ? 5 : waitSeconds;
    }

    public long safeLeaseSeconds() {
        return leaseSeconds <= 0 ? 10 : leaseSeconds;
    }
}
