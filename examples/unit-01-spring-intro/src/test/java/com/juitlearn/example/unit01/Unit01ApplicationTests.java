package com.juitlearn.example.unit01;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.example.unit01.service.GreetingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * Unit 01 整合測試：確認 IoC 容器能建立 Bean、完成建構子注入，並執行啟動 Runner。
 */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class Unit01ApplicationTests {

    /** 由容器注入的服務（若注入失敗，整個 Spring 容器會啟動失敗）。 */
    @Autowired
    private GreetingService greetingService;

    /** 容器內的 GreetingService 已被注入 GreetingFormatter，可以正常產生問候語。 */
    @Test
    void containerInjectsDependencies() {
        assertThat(greetingService.greet("測試")).contains("Hello, 測試!");
    }

    /**
     * 啟動時 CommandLineRunner 會印出問候語。
     *
     * @param output 被捕捉的標準輸出
     */
    @Test
    void runnerPrintsGreetingOnStartup(CapturedOutput output) {
        assertThat(output.getOut()).contains("Hello, Spring!");
    }
}
