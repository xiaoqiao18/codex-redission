package com.example.redissonlockdemo.repository;

import com.example.redissonlockdemo.dto.OrderDto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcClient jdbcClient;

    public OrderRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void create(long userId, String orderNo, BigDecimal amount, String status) {
        jdbcClient.sql("""
                        INSERT INTO orders (user_id, order_no, amount, status)
                        VALUES (:userId, :orderNo, :amount, :status)
                        """)
                .param("userId", userId)
                .param("orderNo", orderNo)
                .param("amount", amount)
                .param("status", status)
                .update();
    }

    public Optional<OrderDto> findByOrderNo(String orderNo) {
        return jdbcClient.sql("""
                        SELECT id, user_id, order_no, amount, status, created_at, updated_at
                        FROM orders
                        WHERE order_no = :orderNo
                        """)
                .param("orderNo", orderNo)
                .query(OrderDto.class)
                .optional();
    }

    public List<OrderDto> findByUserId(long userId) {
        return jdbcClient.sql("""
                        SELECT id, user_id, order_no, amount, status, created_at, updated_at
                        FROM orders
                        WHERE user_id = :userId
                        ORDER BY id DESC
                        LIMIT 50
                        """)
                .param("userId", userId)
                .query(OrderDto.class)
                .list();
    }
}
