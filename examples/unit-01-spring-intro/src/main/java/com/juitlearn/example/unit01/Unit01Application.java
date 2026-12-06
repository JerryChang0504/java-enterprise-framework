package com.juitlearn.example.unit01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Unit 01 - Spring 框架介紹
 * 示範 Spring 的 IoC 容器如何建立 Bean，並透過建構子注入（Constructor Injection）
 * 把一個 Bean 的相依元件交給容器處理，而不是在程式裡自己 new 出來。
 *
 * <p>套件分層：
 * <ul>
 *   <li>{@code component} - 被注入的底層元件</li>
 *   <li>{@code service} - 業務邏輯，依賴 component</li>
 *   <li>{@code config} - Bean 組態與啟動 Runner</li>
 * </ul>
 */
@SpringBootApplication
public class Unit01Application {

    /**
     * 應用程式進入點，啟動 Spring Boot 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit01Application.class, args);
    }
}
