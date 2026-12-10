package com.juitlearn.example.totp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 補充範例：TOTP 雙因素認證的啟動類別。
 *
 * <p>流程：帳號密碼登入 → 若已啟用 TOTP，再輸入 Authenticator 的 6 位數動態碼 → 進入受保護頁面。
 * 啟動時依 {@code sql/mysql/schema.sql} 建表並由 {@code DataInitializer} 建立示範使用者，
 * 關閉時由 {@code DatabaseShutdownCleaner} 刪除資料表。</p>
 */
@SpringBootApplication
public class TotpApplication {

    /**
     * 程式進入點。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(TotpApplication.class, args);
    }
}
