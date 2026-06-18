package com.example.redissonlockdemo.dto;

public record LockResult(
        String lockType,
        String lockName,
        boolean locked,
        String orderNo,
        Long orderId,
        Integer stockAfter,
        long elapsedMillis,
        String threadName
) {
}
