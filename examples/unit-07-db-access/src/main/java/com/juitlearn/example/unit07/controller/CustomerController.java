package com.juitlearn.example.unit07.controller;

import com.juitlearn.example.unit07.entity.Customer;
import com.juitlearn.example.unit07.repository.CustomerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 客戶資料的 REST API，底層用 {@link CustomerRepository}（JdbcTemplate）直接下 SQL。 */
@Tag(name = "Customer", description = "客戶資料 API（JdbcTemplate 版本）")
@RestController
public class CustomerController {

    /** 客戶資料存取物件（JdbcTemplate 版本）。 */
    private final CustomerRepository customerRepository;

    /**
     * 以建構子注入 {@link CustomerRepository}。
     *
     * @param customerRepository 客戶資料存取物件
     */
    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * 查詢所有客戶。
     *
     * @return 所有客戶資料的清單
     */
    @Operation(summary = "查詢所有客戶")
    @GetMapping("/customers")
    List<Customer> list() {
        return customerRepository.findAll();
    }

    /**
     * 新增一筆客戶資料。
     *
     * @param name  客戶姓名
     * @param phone 客戶電話
     * @return 簡單的文字訊息，表示新增結果
     */
    @Operation(summary = "新增客戶", description = "name／phone 皆以表單參數傳入")
    @PostMapping("/customers")
    String create(@RequestParam String name, @RequestParam String phone) {
        customerRepository.insert(name, phone);
        return "新增成功";
    }
}
