package com.juitlearn.example.unit01.config;

import com.juitlearn.example.unit01.service.GreetingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 示範用的組態類別，註冊啟動後自動執行的 Runner。
 */
@Configuration
public class DemoConfig {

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
}
