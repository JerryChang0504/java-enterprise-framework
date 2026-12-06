package com.juitlearn.example.unit05.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 示範 Thymeleaf 的 th:each / th:if / th:unless 等條件與迴圈語法。
 */
@Controller
public class ItemsController {

    /**
     * 顯示一份固定的品項清單，給 Thymeleaf 樣板用迴圈渲染。
     *
     * @param model 放進頁面渲染所需資料的容器
     * @return view 名稱，會解析成 templates/items.html
     */
    @GetMapping("/items")
    String items(Model model) {
        model.addAttribute("items", List.of("筆記本", "鍵盤", "滑鼠"));
        return "items";
    }
}
