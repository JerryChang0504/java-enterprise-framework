package com.juitlearn.example.unit06c;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Unit 06c 應用程式進入點：一個小型會員 API，用來示範各層的自動化測試。 */
@SpringBootApplication
public class Unit06cApplication {

    /**
     * 啟動 Spring Boot 應用程式。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit06cApplication.class, args);
    }
}
