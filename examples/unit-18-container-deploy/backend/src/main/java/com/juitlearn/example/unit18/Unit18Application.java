package com.juitlearn.example.unit18;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 18 容器化範例的 Spring Boot 進入點。
 * 提供商品查詢／新增 REST API，資料存放在 MySQL（容器）或 H2（本機 h2 profile）。
 */
@SpringBootApplication
public class Unit18Application {

    /**
     * 應用程式進入點。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit18Application.class, args);
    }
}
