package com.example.redissonlockdemo.controller;

import com.example.redissonlockdemo.dto.ApiResponse;
import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.service.lock.CountDownLatchService;
import com.example.redissonlockdemo.service.lock.FairLockService;
import com.example.redissonlockdemo.service.lock.MultiLockService;
import com.example.redissonlockdemo.service.lock.ReadWriteLockService;
import com.example.redissonlockdemo.service.lock.ReentrantLockService;
import com.example.redissonlockdemo.service.lock.SemaphoreLockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/locks")
public class LockController {

    private final ReentrantLockService reentrantLockService;
    private final FairLockService fairLockService;
    private final ReadWriteLockService readWriteLockService;
    private final SemaphoreLockService semaphoreLockService;
    private final MultiLockService multiLockService;
    private final CountDownLatchService countDownLatchService;

    public LockController(
            ReentrantLockService reentrantLockService,
            FairLockService fairLockService,
            ReadWriteLockService readWriteLockService,
            SemaphoreLockService semaphoreLockService,
            MultiLockService multiLockService,
            CountDownLatchService countDownLatchService
    ) {
        this.reentrantLockService = reentrantLockService;
        this.fairLockService = fairLockService;
        this.readWriteLockService = readWriteLockService;
        this.semaphoreLockService = semaphoreLockService;
        this.multiLockService = multiLockService;
        this.countDownLatchService = countDownLatchService;
    }

    @PostMapping("/reentrant/order")
    public ApiResponse<LockResult> reentrantLockOrder(@Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(reentrantLockService.createOrder(request));
    }

    @PostMapping("/fair/order")
    public ApiResponse<LockResult> fairLockOrder(@Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(fairLockService.createOrder(request));
    }

    @PostMapping("/read-write/write/order")
    public ApiResponse<LockResult> writeLockOrder(@Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(readWriteLockService.createOrderWithWriteLock(request));
    }

    @PostMapping("/read-write/read/user/{userId}")
    public ApiResponse<UserDto> readLockUser(
            @PathVariable long userId,
            @RequestParam(defaultValue = "5") long waitSeconds,
            @RequestParam(defaultValue = "10") long leaseSeconds,
            @RequestParam(defaultValue = "0") long simulateMillis
    ) {
        return ApiResponse.ok(readWriteLockService.readUserWithReadLock(userId, waitSeconds, leaseSeconds, simulateMillis));
    }

    @PostMapping("/semaphore/{userId}/init")
    public ApiResponse<Boolean> initSemaphore(@PathVariable long userId, @RequestParam(defaultValue = "3") int permits) {
        return ApiResponse.ok(semaphoreLockService.initPermits("semaphore:user:" + userId, permits));
    }

    @PostMapping("/semaphore/order")
    public ApiResponse<LockResult> semaphoreOrder(@Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(semaphoreLockService.createOrder(request));
    }

    @PostMapping("/multi/order")
    public ApiResponse<LockResult> multiLockOrder(@Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(multiLockService.createOrder(request));
    }

    @PostMapping("/latch/{name}/init")
    public ApiResponse<Boolean> initLatch(@PathVariable String name, @RequestParam(defaultValue = "3") long count) {
        return ApiResponse.ok(countDownLatchService.init(name, count));
    }

    @PostMapping("/latch/{name}/count-down")
    public ApiResponse<String> countDown(@PathVariable String name) {
        countDownLatchService.countDown(name);
        return ApiResponse.ok("counted down: " + name);
    }

    @PostMapping("/latch/{name}/await-order")
    public ApiResponse<LockResult> latchAwaitOrder(@PathVariable String name, @Valid @RequestBody LockOrderRequest request) {
        return ApiResponse.ok(countDownLatchService.awaitThenCreateOrder(name, request));
    }
}
