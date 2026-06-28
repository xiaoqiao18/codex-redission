package com.example.redissonlockdemo.demo.aop;

import org.springframework.stereotype.Service;

@Service
public class AopService {

    public void save() {
        System.out.println("Target");
    }
}
