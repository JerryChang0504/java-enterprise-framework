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

@Tag(name = "Customer", description = "客戶資料 API（JdbcTemplate 版本）")
@RestController
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Operation(summary = "查詢所有客戶")
    @GetMapping("/customers")
    List<Customer> list() {
        return customerRepository.findAll();
    }

    @Operation(summary = "新增客戶", description = "name／phone 皆以表單參數傳入")
    @PostMapping("/customers")
    String create(@RequestParam String name, @RequestParam String phone) {
        customerRepository.insert(name, phone);
        return "新增成功";
    }
}
