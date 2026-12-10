package com.juitlearn.example.unit01.component;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * GreetingFormatter 單元測試：不啟動 Spring，直接 new 物件測試。
 */
class GreetingFormatterTest {

    /** 格式化結果要包含傳入的名字。 */
    @Test
    void formatIncludesName() {
        GreetingFormatter formatter = new GreetingFormatter();

        assertThat(formatter.format("Spring")).startsWith("Hello, Spring!");
    }
}
