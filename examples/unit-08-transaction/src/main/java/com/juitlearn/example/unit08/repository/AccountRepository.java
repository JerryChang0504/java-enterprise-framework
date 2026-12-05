package com.juitlearn.example.unit08.repository;

import com.juitlearn.example.unit08.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
