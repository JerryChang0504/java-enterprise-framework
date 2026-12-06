package com.juitlearn.example.unit02;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 02 - SpringBoot 介紹
 * 最小可執行的 Spring Boot Web 專案：一個內嵌 Tomcat + 一個 REST 端點
 * （端點寫在 {@code controller.HelloController}）。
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
}
