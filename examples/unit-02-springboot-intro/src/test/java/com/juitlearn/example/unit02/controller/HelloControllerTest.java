package com.juitlearn.example.unit02.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * HelloController 的 Web 層測試：用 MockMvc 模擬 HTTP 請求，不需要真的啟動 Tomcat。
 */
@WebMvcTest(HelloController.class)
class HelloControllerTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 沒帶 name 參數時使用預設值「世界」。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void helloUsesDefaultName() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hello, 世界!")));
    }

    /**
     * 帶 name 參數時回應要包含該名字。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void helloUsesGivenName() throws Exception {
        mockMvc.perform(get("/hello").param("name", "Spring"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hello, Spring!")));
    }
}
