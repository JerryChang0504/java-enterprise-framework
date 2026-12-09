package com.juitlearn.example.googlelogin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 補充範例：Google OAuth2 / OpenID Connect 登入的啟動類別。
 *
 * <p>啟動時會依 {@code sql/mysql/schema.sql} 建立資料表並載入初始資料，
 * 應用關閉時由 {@code DatabaseShutdownCleaner} 刪除資料表。</p>
 */
@SpringBootApplication
public class GoogleLoginApplication {

    /**
     * 程式進入點。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(GoogleLoginApplication.class, args);
    }
}
