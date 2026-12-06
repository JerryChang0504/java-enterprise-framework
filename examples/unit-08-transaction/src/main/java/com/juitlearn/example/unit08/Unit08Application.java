package com.juitlearn.example.unit08;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * unit-08-transaction 的 Spring Boot 進入點。
 * 示範 {@code @Transactional} 交易管理與轉帳失敗時的 rollback。
 */
@SpringBootApplication
public class Unit08Application {

    /**
     * 應用程式主進入點，啟動內嵌 Tomcat 與 Spring 容器。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(Unit08Application.class, args);
    }

    /**
     * 啟動時自動塞入兩筆示範帳戶（alice／bob），方便一啟動就能馬上示範轉帳。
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
