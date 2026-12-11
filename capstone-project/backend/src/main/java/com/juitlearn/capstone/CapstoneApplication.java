package com.juitlearn.capstone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 期末專題 迷你商店後端的進入點：Spring Boot + Spring Security(JWT) + JPA + MySQL。 */
@SpringBootApplication
public class CapstoneApplication {

    /**
     * 啟動應用程式。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(CapstoneApplication.class, args);
    }
}
