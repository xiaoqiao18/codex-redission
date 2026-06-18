package com.example.redissonlockdemo.service.lock;

import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.exception.BusinessException;
import com.example.redissonlockdemo.service.UserService;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class ReadWriteLockService {

    private final RedissonClient redissonClient;
    private final LockedOrderExecutor lockedOrderExecutor;
    private final UserService userService;

    public ReadWriteLockService(RedissonClient redissonClient, LockedOrderExecutor lockedOrderExecutor, UserService userService) {
        this.redissonClient = redissonClient;
        this.lockedOrderExecutor = lockedOrderExecutor;
        this.userService = userService;
    }

    public LockResult createOrderWithWriteLock(LockOrderRequest request) {
        String lockName = "rw-lock:user:" + request.userId();
        RReadWriteLock readWriteLock = redissonClient.getReadWriteLock(lockName);
        RLock lock = readWriteLock.writeLock();
        boolean locked = false;
        long begin = System.currentTimeMillis();
        String orderNo = "WL-" + UUID.randomUUID();
        try {
            locked = lock.tryLock(request.safeWaitSeconds(), request.safeLeaseSeconds(), TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("failed to acquire write lock: " + lockName);
            }
            return lockedOrderExecutor.createOrder("RReadWriteLock.writeLock", lockName, orderNo, request, begin);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("write lock interrupted");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public UserDto readUserWithReadLock(long userId, long waitSeconds, long leaseSeconds, long simulateMillis) {
        String lockName = "rw-lock:user:" + userId;
        RReadWriteLock readWriteLock = redissonClient.getReadWriteLock(lockName);
        RLock lock = readWriteLock.readLock();
        boolean locked = false;
        try {
            locked = lock.tryLock(waitSeconds <= 0 ? 5 : waitSeconds, leaseSeconds <= 0 ? 10 : leaseSeconds, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("failed to acquire read lock: " + lockName);
            }
            sleep(simulateMillis);
            return userService.get(userId);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("read lock interrupted");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("read operation interrupted");
        }
    }
}
