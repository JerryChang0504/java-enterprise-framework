package com.juitlearn.example.unit06b;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-06b-swagger 的 Spring Boot 進入點。
 * 以一個獨立的 Task CRUD API 示範完整的 Swagger／OpenAPI 註解用法。
 */
@SpringBootApplication
public class Unit06bApplication {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit06bApplication.class, args);
    }
}
