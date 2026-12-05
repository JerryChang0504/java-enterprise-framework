package com.juitlearn.example.unit07.controller;

import com.juitlearn.example.unit07.entity.Customer;
import com.juitlearn.example.unit07.repository.CustomerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/customers")
    List<Customer> list() {
        return customerRepository.findAll();
    }

    @PostMapping("/customers")
    String create(@RequestParam String name, @RequestParam String phone) {
        customerRepository.insert(name, phone);
        return "新增成功";
    }
}
