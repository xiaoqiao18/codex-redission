package com.example.redissonlockdemo.demo.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FactoryTestController {

    @Autowired
    private Car car;

    @Autowired
    private CarFactoryBean carFactoryBean;

    @RequestMapping("/car")
    public String showCar() {
        return car.toString() + " " + carFactoryBean;
    }
}
