package com.juitlearn.example.unit06;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-06-restful-api 的 Spring Boot 進入點。
 * 示範完整的 RESTful API（Member CRUD），並額外提供 JSP 前端畫面與 Swagger 文件。
 */
@SpringBootApplication
public class Unit06Application {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit06Application.class, args);
    }
}
