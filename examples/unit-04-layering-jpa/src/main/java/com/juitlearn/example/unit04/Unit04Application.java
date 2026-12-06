package com.juitlearn.example.unit04;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 04 - 專案分層與 JPA 連線。
 * 示範 Controller／Service／Repository／Entity 的標準分層，
 * 並用 Spring Data JPA 存取 H2 資料庫。
 */
@SpringBootApplication
public class Unit04Application {
    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit04Application.class, args);
    }
}
