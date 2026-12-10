package com.juitlearn.example.unit06c.config;

import com.juitlearn.example.unit06c.entity.Member;
import com.juitlearn.example.unit06c.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 啟動時建立兩筆示範會員。 */
@Configuration
public class DataInitializer {

    /**
     * 建立示範資料。
     *
     * @param repository 會員資料存取
     * @return 啟動後執行的初始化工作
     */
    @Bean
    CommandLineRunner seedMembers(MemberRepository repository) {
        return args -> {
            repository.save(new Member(null, "王小明", "wang@example.com"));
            repository.save(new Member(null, "李小華", "lee@example.com"));
        };
    }
}
