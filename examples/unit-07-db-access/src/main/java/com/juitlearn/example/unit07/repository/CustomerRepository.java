package com.juitlearn.example.unit07.repository;

import com.juitlearn.example.unit07.entity.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 直接使用 JdbcTemplate 手寫 SQL，對照 Unit 04 的 Spring Data JPA，
 * 感受「自己寫 SQL」與「框架幫你產生 SQL」的差異。
 */
@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Customer> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, phone FROM customer",
                (rs, rowNum) -> new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("phone"))
        );
    }

    public int insert(String name, String phone) {
        return jdbcTemplate.update(
                "INSERT INTO customer (name, phone) VALUES (?, ?)", name, phone
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM customer WHERE id = ?", id);
    }
}
