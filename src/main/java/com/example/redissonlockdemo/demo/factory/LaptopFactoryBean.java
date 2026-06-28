package com.example.redissonlockdemo.demo.factory;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.stereotype.Component;


@Component
public class LaptopFactoryBean implements FactoryBean<Laptop> {
    @Override
    public Laptop getObject() throws Exception {
        return new Laptop();
    }

    @Override
    public Class<Laptop> getObjectType() {
        return Laptop.class;
    }


}
