package com.example.redissonlockdemo.service.lock;

import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.exception.BusinessException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class FairLockService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;

    public FairLockService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
    }

    public LockResult createOrder(LockOrderRequest request) {
        String lockName = "fair-lock:user:" + request.userId();
        RLock lock = redissonClient.getFairLock(lockName);
        boolean locked = false;
        long begin = System.currentTimeMillis();
        String orderNo = "FL-" + UUID.randomUUID();
        try {
            locked = lock.tryLock(request.safeWaitSeconds(), request.safeLeaseSeconds(), TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("failed to acquire fair lock: " + lockName);
            }
            return lockedOrderExecutor.createOrder("RFairLock", lockName, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("fair lock interrupted");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
