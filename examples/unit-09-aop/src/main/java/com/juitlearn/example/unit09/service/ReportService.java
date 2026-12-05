package com.juitlearn.example.unit09.service;

import org.springframework.stereotype.Service;

@Service
public class ReportService {

    /** 故意模擬一個「比較慢」的方法，讓 Aspect 的計時效果看得出來。 */
    public String generate(String name) throws InterruptedException {
        Thread.sleep(300);
        return "報表已產生：" + name;
    }
}
