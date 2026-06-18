package com.example.redissonlockdemo.service.lock;

import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.exception.BusinessException;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class SemaphoreLockService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;

    public SemaphoreLockService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
    }

    public boolean initPermits(String name, int permits) {
        RSemaphore semaphore = redissonClient.getSemaphore(name);
        return semaphore.trySetPermits(permits);
    }

    public LockResult createOrder(LockOrderRequest request) {
        String lockName = "semaphore:user:" + request.userId();
        RSemaphore semaphore = redissonClient.getSemaphore(lockName);
        boolean acquired = false;
        long begin = System.currentTimeMillis();
        String orderNo = "SL-" + UUID.randomUUID();
        try {
            acquired = semaphore.tryAcquire(1, request.safeWaitSeconds(), TimeUnit.SECONDS);
            if (!acquired) {
                throw new BusinessException("failed to acquire semaphore: " + lockName);
            }
            return lockedOrderExecutor.createOrder("RSemaphore", lockName, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("semaphore interrupted");
        } finally {
            if (acquired) {
                semaphore.release();
            }
        }
    }
}
