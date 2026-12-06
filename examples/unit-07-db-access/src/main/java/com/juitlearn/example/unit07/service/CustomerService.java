package com.juitlearn.example.unit07.service;

import com.juitlearn.example.unit07.entity.Customer;
import com.juitlearn.example.unit07.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客戶資料的業務邏輯層，夾在 Controller 與 {@link CustomerRepository}（JdbcTemplate）之間，
 * REST 與 JSP 兩組 Controller 共用，不直接碰 SQL。
 */
@Service
public class CustomerService {

    /** 客戶資料存取物件（JdbcTemplate 版本）。 */
    private final CustomerRepository customerRepository;

    /**
     * 以建構子注入 {@link CustomerRepository}。
     *
     * @param customerRepository 客戶資料存取物件
     */
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * 查詢所有客戶。
     *
     * @return 所有客戶資料的清單
     */
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /**
     * 新增一筆客戶資料。
     *
     * @param name  客戶姓名
     * @param phone 客戶電話
     */
    public void create(String name, String phone) {
        customerRepository.insert(name, phone);
    }

    /**
     * 刪除指定 id 的客戶。
     *
     * @param id 要刪除的客戶 id
     */
    public void delete(Long id) {
        customerRepository.deleteById(id);
    }
}
