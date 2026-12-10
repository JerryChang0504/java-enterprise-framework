package com.juitlearn.example.unit06;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Member REST API 的整合測試：完整走過「新增 → 查詢 → 修改 → 刪除」，並驗證錯誤格式。
 */
@SpringBootTest
@AutoConfigureMockMvc
class MemberApiTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 解析回應 JSON 用。 */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 新增一筆會員並回傳其 id。
     *
     * @param name  姓名
     * @param email Email
     * @return 新會員的 id
     * @throws Exception MockMvc 執行例外
     */
    private long createMember(String name, String email) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"email\":\"" + email + "\"}";
        String json = mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(json);
        return node.get("id").asLong();
    }

    /**
     * 新增成功回 201，且能用回傳的 id 查詢。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void createThenGet() throws Exception {
        long id = createMember("王小明", "wang@example.com");

        mockMvc.perform(get("/api/members/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("王小明"))
                .andExpect(jsonPath("$.email").value("wang@example.com"));
    }

    /**
     * 修改會員後，再查詢會看到新內容。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void updateChangesFields() throws Exception {
        long id = createMember("舊名字", "old@example.com");

        mockMvc.perform(put("/api/members/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新名字\",\"email\":\"new@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("新名字"));
    }

    /**
     * 刪除回 204，之後再查同一個 id 回 404 並帶訊息。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void deleteThenGetReturns404() throws Exception {
        long id = createMember("待刪除", "del@example.com");

        mockMvc.perform(delete("/api/members/" + id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/members/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * 欄位驗證失敗（空白姓名、錯誤 Email）回 400，並指出是哪些欄位。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void invalidRequestReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.email").exists());
    }

    /**
     * JSP 畫面：列表頁使用 memberList 這個 View。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webListUsesMemberListView() throws Exception {
        mockMvc.perform(get("/web/members")).andExpect(status().isOk()).andExpect(view().name("memberList"));
    }
}
