package com.juitlearn.example.unit04.controller;

import com.juitlearn.example.unit04.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 瀏覽器可直接操作的 JSP 畫面，跟上面的 {@link ProductController}（REST API，
 * 路徑 /products）並存：REST API 給前端／API 呼叫方用，這裡的 /web/products
 * 給瀏覽器直接看畫面用，兩者共用同一個 ProductService。
 */
@Controller
public class ProductViewController {

    private final ProductService productService;

    public ProductViewController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/web/products")
    String list(Model model) {
        model.addAttribute("products", productService.listAll());
        return "productList";
    }

    @GetMapping("/web/products/new")
    String newForm() {
        return "productForm";
    }

    @PostMapping("/web/products")
    String create(@RequestParam String name, @RequestParam Double price) {
        productService.create(name, price);
        return "redirect:/web/products";
    }

    @PostMapping("/web/products/{id}/delete")
    String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/web/products";
    }
}
