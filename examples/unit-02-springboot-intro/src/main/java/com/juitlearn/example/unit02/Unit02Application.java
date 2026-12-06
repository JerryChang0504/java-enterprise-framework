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

    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit02Application.class, args);
    }

    /**
     * 最小示範用的 REST 控制器（Controller），示範一個 Spring Boot 內嵌 Web 應用
     * 最簡單的 HTTP 進入點長什麼樣子。
     */
    @RestController
    static class HelloController {

        /**
         * 回傳一句問候語。
         *
         * @param name 要問候的對象名稱，未帶參數時預設為「世界」
         * @return 問候語字串
         */
        @GetMapping("/hello")
        String hello(@RequestParam(defaultValue = "世界") String name) {
            return "Hello, " + name + "! 這是你的第一個 Spring Boot 專案。";
        }
    }
}
