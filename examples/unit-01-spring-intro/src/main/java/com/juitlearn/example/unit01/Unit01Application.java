package com.juitlearn.example.unit01;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Unit 01 - Spring 框架介紹
 * 示範 Spring 的 IoC 容器如何建立 Bean，並透過建構子注入（Constructor Injection）
 * 把一個 Bean 的相依元件交給容器處理，而不是在程式裡自己 new 出來。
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

    /**
     * 註冊一個 {@link CommandLineRunner} Bean，應用程式啟動完成後會自動執行，
     * 用來示範從容器拿到 {@link GreetingService} 並呼叫它。
     *
     * @param greetingService 由容器注入的問候服務
     * @return 啟動時執行的 Runner
     */
    @Bean
    CommandLineRunner demo(GreetingService greetingService) {
        return args -> System.out.println(greetingService.greet("Spring"));
    }

    /**
     * 負責組字串的小元件（Component），純粹示範一個「被注入」的 Bean。
     */
    @Component
    static class GreetingFormatter {
        /**
         * 組出問候語字串。
         *
         * @param name 要問候的對象名稱
         * @return 組好的問候語
         */
        String format(String name) {
            return "Hello, " + name + "! 這段文字是由容器注入的 GreetingFormatter 產生的。";
        }
    }

    /**
     * 問候服務（Service），透過建構子注入依賴 {@link GreetingFormatter}，
     * 示範 Spring IoC 容器如何自動組裝物件之間的相依關係。
     */
    @Service
    static class GreetingService {
        /** 實際負責組字串的元件，由容器透過建構子注入，而非自行 new 出來。 */
        private final GreetingFormatter formatter;

        /**
         * 建構子注入：{@link GreetingFormatter} 不是自己 new 出來的，而是 Spring 容器在建立
         * {@code GreetingService} 這個 Bean 時自動找到並傳進來的。
         *
         * @param formatter 容器注入的格式化元件
         */
        GreetingService(GreetingFormatter formatter) {
            this.formatter = formatter;
        }

        /**
         * 對外提供的問候方法。
         *
         * @param name 要問候的對象名稱
         * @return 問候語字串
         */
        String greet(String name) {
            return formatter.format(name);
        }
    }
}
