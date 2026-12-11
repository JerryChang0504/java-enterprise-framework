package com.juitlearn.example.unit17c.config;

import com.juitlearn.example.unit17c.entity.Role;
import com.juitlearn.example.unit17c.entity.ShopUser;
import com.juitlearn.example.unit17c.repository.ShopUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 啟動時建立示範帳號。BCrypt 雜湊每次都不同，無法寫死在 SQL 腳本，所以用程式建立（商品資料則在 data.sql）。
 * 帳號：admin@demo.com／admin1234（ADMIN）、user@demo.com／user1234（USER），與前端 mock 一致。
 */
@Configuration
public class DataInitializer {

    /**
     * 建立示範會員。
     *
     * @param users 會員資料存取
     * @param encoder 密碼雜湊器
     * @return 啟動後執行的初始化工作
     */
    @Bean
    CommandLineRunner seedUsers(ShopUserRepository users, PasswordEncoder encoder) {
        return args -> {
            users.save(new ShopUser(null, "user@demo.com", encoder.encode("user1234"), "小明", Role.USER));
            users.save(new ShopUser(null, "admin@demo.com", encoder.encode("admin1234"), "管理員", Role.ADMIN));
        };
    }
}
