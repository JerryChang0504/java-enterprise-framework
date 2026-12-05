package com.juitlearn.example.unit08;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Unit08Application {
    public static void main(String[] args) {
        SpringApplication.run(Unit08Application.class, args);
    }

    @Bean
    CommandLineRunner seedAccounts(AccountRepository accountRepository) {
        return args -> {
            accountRepository.save(new Account("alice", 1000));
            accountRepository.save(new Account("bob", 500));
        };
    }
}
