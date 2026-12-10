package com.juitlearn.example.totp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 基礎 Bean 設定：密碼雜湊器。
 */
@Configuration
public class TotpConfig {

    /**
     * 密碼雜湊器：BCrypt（每次雜湊自動加鹽，資料庫只存雜湊值，不存明碼）。
     *
     * @return BCrypt 密碼雜湊器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
