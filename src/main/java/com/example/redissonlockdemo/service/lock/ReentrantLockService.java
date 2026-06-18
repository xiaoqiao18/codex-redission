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
public class ReentrantLockService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;

    public ReentrantLockService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
    }

    public LockResult createOrder(LockOrderRequest request) {
        String lockName = "lock:user:" + request.userId();
        RLock lock = redissonClient.getLock(lockName);
        return executeWithLock("RLock", lockName, lock, request);
    }

    private LockResult executeWithLock(String lockType, String lockName, RLock lock, LockOrderRequest request) {
        long begin = System.currentTimeMillis();
        boolean locked = false;
        String orderNo = "RL-" + UUID.randomUUID();
        try {
            locked = lock.tryLock(request.safeWaitSeconds(), request.safeLeaseSeconds(), TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("failed to acquire lock: " + lockName);
            }
            return lockedOrderExecutor.createOrder(lockType, lockName, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("lock interrupted");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
