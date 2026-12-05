package com.juitlearn.example.unit03;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Unit 03 - SpringMVC 介紹
 * 傳統 Spring MVC 風格：Controller 方法回傳「view 名稱」（字串），
 * 由 ViewResolver 找到對應的樣板並渲染，跟 Unit 02 直接回傳資料的 REST 風格不同。
 */
@SpringBootApplication
public class Unit03Application {

    public static void main(String[] args) {
        SpringApplication.run(Unit03Application.class, args);
    }

    @Controller
    static class GreetingController {

        @GetMapping("/greeting")
        String greeting(@RequestParam(defaultValue = "世界") String name, Model model) {
            model.addAttribute("name", name);
            return "greeting"; // 回傳的是 view 名稱，會解析成 templates/greeting.html
        }
    }
}
