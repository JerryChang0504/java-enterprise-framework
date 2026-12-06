package com.juitlearn.example.explogin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * exp-login-lab：最小化的登入／登出流程示範（原創範例程式碼，非逐字複製原始講義）。
 */
@SpringBootApplication
public class ExpLoginLabApplication {
    /**
     * 應用程式進入點，啟動內嵌 Tomcat 與 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(ExpLoginLabApplication.class, args);
    }
}
