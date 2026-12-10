package com.juitlearn.example.unit08b.config;

import com.juitlearn.example.unit08b.entity.AppUser;
import com.juitlearn.example.unit08b.entity.Member;
import com.juitlearn.example.unit08b.entity.Role;
import com.juitlearn.example.unit08b.repository.AppUserRepository;
import com.juitlearn.example.unit08b.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 啟動時建立示範資料。BCrypt 雜湊每次都不同，無法寫死在 SQL 腳本，所以用程式建立。
 * 帳號：admin／admin123（ADMIN）、user／user123（USER）。
 */
@Configuration
public class DataInitializer {

    /**
     * 建立示範使用者與會員。
     *
     * @param users 使用者資料存取
     * @param members 會員資料存取
     * @param encoder 密碼雜湊器
     * @return 啟動後執行的初始化工作
     */
    @Bean
    CommandLineRunner seedData(AppUserRepository users, MemberRepository members, PasswordEncoder encoder) {
        return args -> {
            users.save(new AppUser(null, "admin", encoder.encode("admin123"), Role.ADMIN));
            users.save(new AppUser(null, "user", encoder.encode("user123"), Role.USER));
            members.save(new Member(null, "王小明", "wang@example.com"));
            members.save(new Member(null, "李小華", "lee@example.com"));
        };
    }
}
