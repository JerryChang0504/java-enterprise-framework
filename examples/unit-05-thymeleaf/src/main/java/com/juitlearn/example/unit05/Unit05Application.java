package com.juitlearn.example.unit05;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 05 - Thymeleaf 樣板引擎。
 * 示範用 Thymeleaf 的迴圈／條件渲染語法畫出資料列表。
 */
@SpringBootApplication
public class Unit05Application {
    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit05Application.class, args);
    }
}
