package com.juitlearn.example.unit09;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-09-aop 的 Spring Boot 進入點。
 * 示範 AOP 切面導向程式設計：用 {@code @Around} 包住方法呼叫，統一記錄日誌／計時。
 */
@SpringBootApplication
public class Unit09Application {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit09Application.class, args);
    }
}
