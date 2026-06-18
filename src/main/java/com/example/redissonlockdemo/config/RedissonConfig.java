package com.example.redissonlockdemo.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(
            @Value("${redisson.single-server-config.address}") String address,
            @Value("${redisson.single-server-config.database}") int database,
            @Value("${redisson.single-server-config.connection-minimum-idle-size}") int minimumIdleSize,
            @Value("${redisson.single-server-config.connection-pool-size}") int poolSize
    ) {
        Config config = new Config();
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(database)
                .setConnectionMinimumIdleSize(minimumIdleSize)
                .setConnectionPoolSize(poolSize);
        return Redisson.create(config);
    }
}
