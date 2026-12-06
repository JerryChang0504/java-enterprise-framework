package com.juitlearn.example.unit08;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * unit-08-transaction 的 Spring Boot 進入點。
 * 示範 {@code @Transactional} 交易管理與轉帳失敗時的 rollback
 * （示範帳戶由 {@code config.DataInitializer} 在啟動時建立）。
 */
@SpringBootApplication
public class Unit08Application {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit08Application.class, args);
    }
}
