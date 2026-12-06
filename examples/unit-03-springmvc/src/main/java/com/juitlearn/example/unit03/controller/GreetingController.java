package com.juitlearn.example.unit03.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 傳統 SpringMVC 風格的控制器（Controller），方法回傳的是「view 名稱」字串，
 * 而不是資料本身，示範與 Unit 02 REST 風格的差異。
 */
@Controller
public class GreetingController {

    /**
     * 顯示問候頁面。
     *
     * @param name  要問候的對象名稱，未帶參數時預設為「世界」
     * @param model 放進頁面渲染所需資料的容器
     * @return view 名稱，會解析成 /WEB-INF/views/greeting.jsp
     */
    @GetMapping("/greeting")
    String greeting(@RequestParam(defaultValue = "世界") String name, Model model) {
        model.addAttribute("name", name);
        return "greeting"; // 回傳的是 view 名稱，會解析成 /WEB-INF/views/greeting.jsp
    }
}
