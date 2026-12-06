package com.juitlearn.example.unit03;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 03 - SpringMVC 介紹
 * 傳統 Spring MVC 風格：Controller 方法回傳「view 名稱」（字串），
 * 由 ViewResolver 找到對應的樣板並渲染，跟 Unit 02 直接回傳資料的 REST 風格不同
 * （Controller 寫在 {@code controller.GreetingController}）。
 */
@SpringBootApplication
public class Unit03Application {

    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit03Application.class, args);
    }
}
