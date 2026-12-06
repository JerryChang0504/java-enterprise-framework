package com.juitlearn.example.unit07.controller;

import com.juitlearn.example.unit07.repository.CustomerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 瀏覽器可直接操作的 JSP 畫面，跟 {@link CustomerController}（REST API，
 * 路徑 /customers）並存，共用同一個以 JdbcTemplate 實作的 CustomerRepository。
 */
@Controller
public class CustomerViewController {

    private final CustomerRepository customerRepository;

    public CustomerViewController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/web/customers")
    String list(Model model) {
        model.addAttribute("customers", customerRepository.findAll());
        return "customerList";
    }

    @GetMapping("/web/customers/new")
    String newForm() {
        return "customerForm";
    }

    @PostMapping("/web/customers")
    String create(@RequestParam String name, @RequestParam String phone) {
        customerRepository.insert(name, phone);
        return "redirect:/web/customers";
    }

    @PostMapping("/web/customers/{id}/delete")
    String delete(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return "redirect:/web/customers";
    }
}
