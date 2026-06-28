package com.example.redissonlockdemo.demo.context;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;

public class ContextDemo {
    public static void main(String[] args) {
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory();
//        XmlBeanDefinitionReader reader = new XmlBeanDefinitionReader(factory);
        ClassPathBeanDefinitionScanner scanner = new ClassPathBeanDefinitionScanner(factory);
        scanner.scan("com.example.redissonlockdemo.demo.context");
        System.out.println("load done");
        factory.getBean(ContextService.class);
        System.out.println();
        System.out.println("Start context");
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("com.example.redissonlockdemo.demo.context");
        System.out.println("Load done");
        context.getBean(ContextService.class);
        System.out.println("Stop context");
    }
}
