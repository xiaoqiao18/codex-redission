package com.example.redissonlockdemo.service.lock;

import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.exception.BusinessException;
import org.redisson.api.RCountDownLatch;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CountDownLatchService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;

    public CountDownLatchService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
    }

    public boolean init(String name, long count) {
        return redissonClient.getCountDownLatch(name).trySetCount(count);
    }

    public void countDown(String name) {
        redissonClient.getCountDownLatch(name).countDown();
    }

    public LockResult awaitThenCreateOrder(String name, LockOrderRequest request) {
        RCountDownLatch latch = redissonClient.getCountDownLatch(name);
        long begin = System.currentTimeMillis();
        String orderNo = "CL-" + UUID.randomUUID();
        try {
            boolean released = latch.await(request.safeWaitSeconds(), TimeUnit.SECONDS);
            if (!released) {
                throw new BusinessException("count down latch await timeout: " + name);
            }
            return lockedOrderExecutor.createOrder("RCountDownLatch", name, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("count down latch interrupted");
        }
    }
}
