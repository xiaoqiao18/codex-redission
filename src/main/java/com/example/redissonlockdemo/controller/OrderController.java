package com.example.redissonlockdemo.controller;

import com.example.redissonlockdemo.dto.ApiResponse;
import com.example.redissonlockdemo.dto.CreateOrderRequest;
import com.example.redissonlockdemo.dto.OrderDto;
import com.example.redissonlockdemo.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderDto> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(orderService.create(request));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<OrderDto>> findByUserId(@PathVariable long userId) {
        return ApiResponse.ok(orderService.findByUserId(userId));
    }
}
