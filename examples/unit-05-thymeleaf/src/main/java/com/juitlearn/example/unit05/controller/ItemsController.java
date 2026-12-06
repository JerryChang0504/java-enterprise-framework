package com.juitlearn.example.unit05.controller;

import com.juitlearn.example.unit05.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 示範 Thymeleaf 的 th:each / th:if / th:unless 等條件與迴圈語法。
 */
@Controller
public class ItemsController {

    /** 品項清單的業務邏輯。 */
    private final ItemService itemService;

    /**
     * 以建構子注入 {@link ItemService}。
     *
     * @param itemService 品項業務邏輯
     */
    public ItemsController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * 顯示品項清單，給 Thymeleaf 樣板用迴圈渲染。
     *
     * @param model 放進頁面渲染所需資料的容器
     * @return view 名稱，會解析成 templates/items.html
     */
    @GetMapping("/items")
    String items(Model model) {
        model.addAttribute("items", itemService.findAll());
        return "items";
    }
}
