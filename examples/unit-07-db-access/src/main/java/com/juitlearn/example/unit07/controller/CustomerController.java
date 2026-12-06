package com.juitlearn.example.unit07.controller;

import com.juitlearn.example.unit07.entity.Customer;
import com.juitlearn.example.unit07.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 客戶資料的 REST API，經由 {@link CustomerService} 呼叫 CustomerRepository（JdbcTemplate）下 SQL。 */
@Tag(name = "Customer", description = "客戶資料 API（JdbcTemplate 版本）")
@RestController
public class CustomerController {

    /** 客戶業務邏輯。 */
    private final CustomerService customerService;

    /**
     * 以建構子注入 {@link CustomerService}。
     *
     * @param customerService 客戶業務邏輯
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * 查詢所有客戶。
     *
     * @return 所有客戶資料的清單
     */
    @Operation(summary = "查詢所有客戶")
    @GetMapping("/customers")
    List<Customer> list() {
        return customerService.findAll();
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
        customerService.create(name, phone);
        return "新增成功";
    }
}
