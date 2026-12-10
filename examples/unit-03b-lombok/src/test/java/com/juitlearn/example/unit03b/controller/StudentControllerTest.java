package com.juitlearn.example.unit03b.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * StudentController 的 Web 層測試：before／after 兩個版本的 JSON 應完全相同。
 */
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 手寫版與 Lombok 版序列化後的欄位值一致。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void beforeAndAfterJsonAreTheSame() throws Exception {
        mockMvc.perform(get("/students/compare"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.before.name").value("王小明"))
                .andExpect(jsonPath("$.after.name").value("王小明"))
                .andExpect(jsonPath("$.before.major").value("資訊工程學系"))
                .andExpect(jsonPath("$.after.major").value("資訊工程學系"));
    }
}
