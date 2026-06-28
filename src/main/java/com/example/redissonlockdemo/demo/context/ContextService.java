package com.example.redissonlockdemo.demo.context;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Service
public class ContextService {
    public ContextService() {
        System.out.println("Context Service Constructor");
    }
}
