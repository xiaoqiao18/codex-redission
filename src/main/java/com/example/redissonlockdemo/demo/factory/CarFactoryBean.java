package com.example.redissonlockdemo.demo.factory;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.stereotype.Component;

@Component
public class CarFactoryBean implements FactoryBean<Car> {
    @Override
    public Car getObject() throws Exception {
        //mock complex configuration
        Car car = new Car();
        car.setName("Tesla");
        car.setSpeed(200);
        return car;
    }

    @Override
    public Class<Car> getObjectType() {
        return Car.class;
    }


}
