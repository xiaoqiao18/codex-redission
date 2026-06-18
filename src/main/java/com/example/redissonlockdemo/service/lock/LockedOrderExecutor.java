package com.example.redissonlockdemo.service.lock;

import com.example.redissonlockdemo.dto.LockOrderRequest;
import com.example.redissonlockdemo.dto.LockResult;
import com.example.redissonlockdemo.dto.OrderDto;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.service.OrderService;
import com.example.redissonlockdemo.service.UserService;
import org.springframework.stereotype.Component;

@Component
public class LockedOrderExecutor {

    private final OrderService orderService;
    private final UserService userService;

    public LockedOrderExecutor(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    public LockResult createOrder(String lockType, String lockName, String orderNo, LockOrderRequest request, long begin) {
        OrderDto order = orderService.createOrderAndDecreaseStock(
                request.userId(),
                orderNo,
                request.safeAmount(),
                request.safeQuantity(),
                request.simulateMillis()
        );
        UserDto user = userService.get(request.userId());
        return new LockResult(
                lockType,
                lockName,
                true,
                order.orderNo(),
                order.id(),
                user.stock(),
                System.currentTimeMillis() - begin,
                Thread.currentThread().getName()
        );
    }
}
