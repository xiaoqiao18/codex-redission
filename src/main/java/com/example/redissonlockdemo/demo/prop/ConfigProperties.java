package com.example.redissonlockdemo.demo.prop;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = "custom.properties",encoding = "utf-8")
@PropertySource(value = "application-dev.properties",encoding = "utf-8")
public class ConfigProperties {



    @Bean
    @ConfigurationProperties(prefix = "prop")
    public UserProperties getUser() {
        return new UserProperties();
    }
}
