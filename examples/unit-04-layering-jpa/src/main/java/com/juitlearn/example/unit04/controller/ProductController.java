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

    /** 商品的業務邏輯層，由容器注入。 */
    private final ProductService productService;

    /**
     * 建構子注入：{@link ProductService} 由 Spring 容器建立並傳入。
     *
     * @param productService 商品的業務邏輯層
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 查詢所有商品（JSON）。
     *
     * @return 商品清單
     */
    @GetMapping("/products")
    List<Product> list() {
        return productService.listAll();
    }

    /**
     * 新增一筆商品（JSON）。
     *
     * @param name  商品名稱
     * @param price 商品價格
     * @return 新增後的商品
     */
    @PostMapping("/products")
    Product create(@RequestParam String name, @RequestParam Double price) {
        return productService.create(name, price);
    }
}
