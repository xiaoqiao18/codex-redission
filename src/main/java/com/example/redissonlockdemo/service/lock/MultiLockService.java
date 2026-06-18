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
public class MultiLockService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;

    public MultiLockService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
    }

    public LockResult createOrder(LockOrderRequest request) {
        String userLockName = "multi-lock:user:" + request.userId();
        String orderLockName = "multi-lock:order:create";
        RLock userLock = redissonClient.getLock(userLockName);
        RLock orderLock = redissonClient.getLock(orderLockName);
        RLock multiLock = redissonClient.getMultiLock(userLock, orderLock);
        boolean locked = false;
        long begin = System.currentTimeMillis();
        String orderNo = "ML-" + UUID.randomUUID();
        try {
            locked = multiLock.tryLock(request.safeWaitSeconds(), request.safeLeaseSeconds(), TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("failed to acquire multi lock: " + userLockName + ", " + orderLockName);
            }
            return lockedOrderExecutor.createOrder("RMultiLock", userLockName + " + " + orderLockName, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("multi lock interrupted");
        } finally {
            if (locked && multiLock.isHeldByCurrentThread()) {
                multiLock.unlock();
            }
        }
    }
}
