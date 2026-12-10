package com.juitlearn.example.unit06b;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Task REST API 與 Swagger（OpenAPI）文件的整合測試。
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 解析回應 JSON 用。 */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 啟動時記憶體資料庫預先放了兩筆任務。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void listContainsSeedTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(Matchers.greaterThanOrEqualTo(2)));
    }

    /**
     * 新增 → 修改 → 刪除 → 再查詢 404 的完整流程。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void createUpdateDeleteLifecycle() throws Exception {
        String created = mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"寫測試\",\"done\":false}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(put("/api/tasks/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"寫測試\",\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));

        mockMvc.perform(delete("/api/tasks/" + id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * title 空白時被驗證擋下，回 400。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void blankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"done\":false}"))
                .andExpect(status().isBadRequest());
    }

    /**
     * Swagger：/v3/api-docs 會產生 OpenAPI 文件，並列出 /api/tasks 路徑。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void openApiDocsListTaskEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("/api/tasks")));
    }
}
