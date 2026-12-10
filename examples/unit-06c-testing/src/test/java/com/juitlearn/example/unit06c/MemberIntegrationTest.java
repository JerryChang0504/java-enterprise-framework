package com.juitlearn.example.unit06c;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** 整合測試：啟動完整 Spring 容器（真的 Controller、Service、Repository、H2），驗證各層串起來。最慢，所以只留少數情境。 */
@SpringBootTest
@AutoConfigureMockMvc
class MemberIntegrationTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 新增後立刻能搜尋到，刪除後查不到：資料真的有走到資料庫。 */
    @Test
    @DisplayName("新增 → 搜尋 → 刪除 → 再查得到 404：完整流程")
    void createSearchDeleteFlow() throws Exception {
        String created = mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"整合測試\",\"email\":\"it-flow@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/members/search").param("keyword", "it-flow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/api/members/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/members/" + id)).andExpect(status().isNotFound());
    }

    /** 重複的 Email 在真實資料庫流程中回 409。 */
    @Test
    @DisplayName("重複 Email 回 409（真實 Service + 資料庫）")
    void duplicateEmailReturns409() throws Exception {
        String json = "{\"name\":\"重複\",\"email\":\"it-dup@example.com\"}";
        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }
}
