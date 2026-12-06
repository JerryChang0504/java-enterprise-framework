package com.juitlearn.example.unit02.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 最小示範用的 REST 控制器（Controller），示範一個 Spring Boot 內嵌 Web 應用
 * 最簡單的 HTTP 進入點長什麼樣子。
 */
@RestController
public class HelloController {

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
