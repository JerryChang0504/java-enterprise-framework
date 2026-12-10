package com.juitlearn.example.unit05;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Thymeleaf 頁面測試：Thymeleaf 會真的被渲染成 HTML，所以可以直接檢查頁面內容。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ItemsPageTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * /items 使用 items 模板，Model 內有三個項目。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void itemsPageUsesTemplateAndModel() throws Exception {
        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attribute("items", Matchers.hasSize(3)));
    }

    /**
     * 渲染後的 HTML 要包含每個項目（th:each）與「共 3 項」（th:unless 條件）。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void renderedHtmlContainsEachItemAndCount() throws Exception {
        mockMvc.perform(get("/items"))
                .andExpect(content().string(Matchers.containsString("筆記本")))
                .andExpect(content().string(Matchers.containsString("鍵盤")))
                .andExpect(content().string(Matchers.containsString("滑鼠")))
                .andExpect(content().string(Matchers.containsString("共 3 項")));
    }
}
