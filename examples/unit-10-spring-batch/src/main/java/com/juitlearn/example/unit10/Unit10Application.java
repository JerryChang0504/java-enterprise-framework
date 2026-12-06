package com.juitlearn.example.unit10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-10-spring-batch 的 Spring Boot 進入點。
 * 應用程式啟動時會自動觸發 {@link com.juitlearn.example.unit10.config.BatchConfig} 定義的批次 Job。
 */
@SpringBootApplication
public class Unit10Application {

    /**
     * 應用程式主進入點，啟動 Spring 容器（進而觸發批次 Job 執行）。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit10Application.class, args);
    }
}
