package com.juitlearn.example.unit01.component;

import org.springframework.stereotype.Component;

/**
 * 負責組字串的小元件（Component），純粹示範一個「被注入」的 Bean。
 */
@Component
public class GreetingFormatter {

    /**
     * 組出問候語字串。
     *
     * @param name 要問候的對象名稱
     * @return 組好的問候語
     */
    public String format(String name) {
        return "Hello, " + name + "! 這段文字是由容器注入的 GreetingFormatter 產生的。";
    }
}
