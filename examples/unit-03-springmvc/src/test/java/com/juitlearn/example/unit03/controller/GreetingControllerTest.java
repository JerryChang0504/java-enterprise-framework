package com.juitlearn.example.unit03.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * GreetingController 的 Web 層測試：驗證回傳的 View 名稱與 Model 內容（不實際渲染 JSP）。
 */
@WebMvcTest(GreetingController.class)
class GreetingControllerTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 沒帶 name 時，Model 內的 name 是預設值「世界」，View 是 greeting。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void greetingUsesDefaultName() throws Exception {
        mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(view().name("greeting"))
                .andExpect(model().attribute("name", "世界"));
    }

    /**
     * 帶 name 時，Model 內的 name 是傳入的值。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void greetingUsesGivenName() throws Exception {
        mockMvc.perform(get("/greeting").param("name", "Jerry"))
                .andExpect(view().name("greeting"))
                .andExpect(model().attribute("name", "Jerry"));
    }
}
