package com.example.redissonlockdemo;

import com.example.redissonlockdemo.demo.aop.AopService;
import com.example.redissonlockdemo.demo.prop.UserProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @Autowired
    private UserProperties userProperties;

    @Autowired
    private AopService aopService;

    @RequestMapping("/demo1")
    public String demo1() {
        System.out.println(userProperties);
        return userProperties.toString();
    }

    @RequestMapping("/demo2")
    public String demo2() {
        aopService.save();
        return "demo2";
    }
}
