package com.juitlearn.example.unit03b;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 03b - Lombok 安裝與實務應用。
 * 用同一個 Student 類別的 before（手寫）／after（Lombok）兩個版本對照，
 * 示範常用註解並驗證兩邊行為一致。
 */
@SpringBootApplication
public class Unit03bApplication {
    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit03bApplication.class, args);
    }
}
