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

    /** Spring 提供的 JDBC 輔助工具，負責取得連線、執行 SQL、轉換例外等重複性工作。 */
    private final JdbcTemplate jdbcTemplate;

    /**
     * 以建構子注入 {@link JdbcTemplate}。
     *
     * @param jdbcTemplate Spring 的 JDBC 輔助工具
     */
    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 查詢所有客戶資料。
     *
     * @return 所有客戶的清單（手動把每一列 ResultSet 對應成 Customer 物件）
     */
    public List<Customer> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, phone FROM customer",
                (rs, rowNum) -> new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("phone"))
        );
    }

    /**
     * 新增一筆客戶資料。
     *
     * @param name  客戶姓名
     * @param phone 客戶電話
     * @return 受影響的資料列數（成功時為 1）
     */
    public int insert(String name, String phone) {
        return jdbcTemplate.update(
                "INSERT INTO customer (name, phone) VALUES (?, ?)", name, phone
        );
    }

    /**
     * 依 id 刪除客戶資料。
     *
     * @param id 要刪除的客戶 id
     * @return 受影響的資料列數（成功時為 1，找不到時為 0）
     */
    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM customer WHERE id = ?", id);
    }
}
