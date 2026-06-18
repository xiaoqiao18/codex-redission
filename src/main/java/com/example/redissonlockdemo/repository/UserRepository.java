package com.example.redissonlockdemo.repository;

import com.example.redissonlockdemo.dto.UserDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    public long create(String username, BigDecimal balance, int stock) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (username, balance, stock) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, username);
            statement.setBigDecimal(2, balance);
            statement.setInt(3, stock);
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? 0L : key.longValue();
    }

    public Optional<UserDto> findById(long id) {
        return jdbcClient.sql("""
                        SELECT id, username, balance, stock, version, created_at, updated_at
                        FROM users
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(UserDto.class)
                .optional();
    }

    public int decreaseStock(long id, int quantity) {
        return jdbcClient.sql("""
                        UPDATE users
                        SET stock = stock - :quantity, version = version + 1
                        WHERE id = :id AND stock >= :quantity
                        """)
                .param("id", id)
                .param("quantity", quantity)
                .update();
    }
}
