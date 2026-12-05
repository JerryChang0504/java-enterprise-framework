package com.juitlearn.example.unit04.controller;

import com.juitlearn.example.unit04.entity.Product;
import com.juitlearn.example.unit04.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller 只負責接請求、呼叫 Service、回傳結果，
 * 不直接碰 Repository──這就是「分層」的重點。
 */
@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    List<Product> list() {
        return productService.listAll();
    }

    @PostMapping("/products")
    Product create(@RequestParam String name, @RequestParam Double price) {
        return productService.create(name, price);
    }
}
