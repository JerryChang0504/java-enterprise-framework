package com.juitlearn.example.unit09.service;

import org.springframework.stereotype.Service;

/**
 * 報表產生的業務邏輯服務。
 * 刻意寫得很單純，重點是讓 {@link com.juitlearn.example.unit09.aspect.LoggingAspect} 攔截示範用。
 */
@Service
public class ReportService {

    /**
     * 故意模擬一個「比較慢」的方法（內部 sleep 300ms），讓 Aspect 的計時效果看得出來。
     *
     * @param name 報表的名稱／對象
     * @return 產生完成的報表內容（文字訊息）
     * @throws InterruptedException 模擬耗時處理的 Thread.sleep 被中斷時拋出
     */
    public String generate(String name) throws InterruptedException {
        Thread.sleep(300);
        return "報表已產生：" + name;
    }
}
