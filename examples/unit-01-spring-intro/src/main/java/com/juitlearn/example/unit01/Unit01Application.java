package com.juitlearn.example.unit01;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Unit 01 - Spring 框架介紹
 * 示範 Spring 的 IoC 容器如何建立 Bean，並透過建構子注入（Constructor Injection）
 * 把一個 Bean 的相依元件交給容器處理，而不是在程式裡自己 new 出來。
 */
@SpringBootApplication
public class Unit01Application {

    public static void main(String[] args) {
        SpringApplication.run(Unit01Application.class, args);
    }

    @Bean
    CommandLineRunner demo(GreetingService greetingService) {
        return args -> System.out.println(greetingService.greet("Spring"));
    }

    @Component
    static class GreetingFormatter {
        String format(String name) {
            return "Hello, " + name + "! 這段文字是由容器注入的 GreetingFormatter 產生的。";
        }
    }

    @Service
    static class GreetingService {
        private final GreetingFormatter formatter;

        // 建構子注入：GreetingFormatter 不是自己 new 出來的，而是 Spring 容器在建立
        // GreetingService 這個 Bean 時自動找到並傳進來的。
        GreetingService(GreetingFormatter formatter) {
            this.formatter = formatter;
        }

        String greet(String name) {
            return formatter.format(name);
        }
    }
}
