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

    /** 商品的業務邏輯層，由容器注入，與 {@link ProductController} 共用同一份。 */
    private final ProductService productService;

    /**
     * 建構子注入：{@link ProductService} 由 Spring 容器建立並傳入。
     *
     * @param productService 商品的業務邏輯層
     */
    public ProductViewController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 顯示商品列表頁面。
     *
     * @param model 放進頁面渲染所需資料的容器
     * @return view 名稱，會解析成 /WEB-INF/views/productList.jsp
     */
    @GetMapping("/web/products")
    String list(Model model) {
        model.addAttribute("products", productService.listAll());
        return "productList";
    }

    /**
     * 顯示新增商品的表單頁面。
     *
     * @return view 名稱，會解析成 /WEB-INF/views/productForm.jsp
     */
    @GetMapping("/web/products/new")
    String newForm() {
        return "productForm";
    }

    /**
     * 處理新增商品表單送出，新增後重導回列表頁（Post/Redirect/Get）。
     *
     * @param name  商品名稱
     * @param price 商品價格
     * @return 重導向到 /web/products
     */
    @PostMapping("/web/products")
    String create(@RequestParam String name, @RequestParam Double price) {
        productService.create(name, price);
        return "redirect:/web/products";
    }

    /**
     * 刪除指定商品，完成後重導回列表頁。
     *
     * @param id 要刪除的商品 id
     * @return 重導向到 /web/products
     */
    @PostMapping("/web/products/{id}/delete")
    String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/web/products";
    }
}
