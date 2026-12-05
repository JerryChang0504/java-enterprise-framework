package com.juitlearn.example.unit02;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Unit 02 - SpringBoot 介紹
 * 最小可執行的 Spring Boot Web 專案：一個內嵌 Tomcat + 一個 REST 端點。
 */
@SpringBootApplication
public class Unit02Application {

    public static void main(String[] args) {
        SpringApplication.run(Unit02Application.class, args);
    }

    @RestController
    static class HelloController {

        @GetMapping("/hello")
        String hello(@RequestParam(defaultValue = "世界") String name) {
            return "Hello, " + name + "! 這是你的第一個 Spring Boot 專案。";
        }
    }
}
