package com.juitlearn.example.unit07;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-07-db-access 的 Spring Boot 進入點。
 * 示範用 JdbcTemplate 直接操作資料庫（Customer），並提供 REST API 與 JSP 畫面。
 */
@SpringBootApplication
public class Unit07Application {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit07Application.class, args);
    }
}
