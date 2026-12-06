package com.juitlearn.example.unit01.service;

import com.juitlearn.example.unit01.component.GreetingFormatter;
import org.springframework.stereotype.Service;

/**
 * 問候服務（Service），透過建構子注入依賴 {@link GreetingFormatter}，
 * 示範 Spring IoC 容器如何自動組裝物件之間的相依關係。
 */
@Service
public class GreetingService {

    /** 實際負責組字串的元件，由容器透過建構子注入，而非自行 new 出來。 */
    private final GreetingFormatter formatter;

    /**
     * 建構子注入：{@link GreetingFormatter} 不是自己 new 出來的，而是 Spring 容器在建立
     * {@code GreetingService} 這個 Bean 時自動找到並傳進來的。
     *
     * @param formatter 容器注入的格式化元件
     */
    public GreetingService(GreetingFormatter formatter) {
        this.formatter = formatter;
    }

    /**
     * 對外提供的問候方法。
     *
     * @param name 要問候的對象名稱
     * @return 問候語字串
     */
    public String greet(String name) {
        return formatter.format(name);
    }
}
