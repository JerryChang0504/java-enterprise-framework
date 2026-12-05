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

    @GetMapping("/items")
    String items(Model model) {
        model.addAttribute("items", List.of("筆記本", "鍵盤", "滑鼠"));
        return "items";
    }
}
