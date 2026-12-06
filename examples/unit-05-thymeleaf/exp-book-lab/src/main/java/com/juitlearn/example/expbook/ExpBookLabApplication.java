package com.juitlearn.example.expbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * exp-book-lab：書籍 CRUD 的小型練習，搭配 H2 + JPA + Thymeleaf
 * （原創範例程式碼，非逐字複製原始講義）。
 */
@SpringBootApplication
public class ExpBookLabApplication {
    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(ExpBookLabApplication.class, args);
    }
}
