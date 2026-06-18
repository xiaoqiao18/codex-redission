package com.example.redissonlockdemo.service;

import com.example.redissonlockdemo.dto.CreateOrderRequest;
import com.example.redissonlockdemo.dto.OrderDto;
import com.example.redissonlockdemo.dto.UserDto;
import com.example.redissonlockdemo.exception.BusinessException;
import com.example.redissonlockdemo.repository.OrderRepository;
import com.example.redissonlockdemo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderDto create(CreateOrderRequest request) {
        userRepository.findById(request.userId())
                .orElseThrow(() -> new BusinessException("user not found: " + request.userId()));
        orderRepository.create(request.userId(), request.orderNo(), request.amount(), "CREATED");
        return orderRepository.findByOrderNo(request.orderNo())
                .orElseThrow(() -> new BusinessException("order create failed"));
    }

    public List<OrderDto> findByUserId(long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Transactional
    public OrderDto createOrderAndDecreaseStock(long userId, String orderNo, java.math.BigDecimal amount, int quantity, long simulateMillis) {
        UserDto user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("user not found: " + userId));
        int updated = userRepository.decreaseStock(user.id(), quantity);
        if (updated == 0) {
            throw new BusinessException("stock is not enough for user: " + userId);
        }
        sleep(simulateMillis);
        orderRepository.create(userId, orderNo, amount, "LOCK_CREATED");
        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("order create failed"));
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("operation interrupted");
        }
    }
}
