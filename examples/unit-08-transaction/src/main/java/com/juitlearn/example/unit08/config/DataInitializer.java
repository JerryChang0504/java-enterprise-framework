package com.juitlearn.example.unit08.config;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 啟動時塞入示範資料的設定類別，讓一啟動就能馬上示範轉帳。
 */
@Configuration
public class DataInitializer {

    /**
     * 啟動時自動塞入兩筆示範帳戶（alice／bob）。
     *
     * @param accountRepository 帳戶資料存取介面
     * @return 啟動時執行的 CommandLineRunner
     */
    @Bean
    CommandLineRunner seedAccounts(AccountRepository accountRepository) {
        return args -> {
            accountRepository.save(new Account("alice", 1000));
            accountRepository.save(new Account("bob", 500));
        };
    }
}
