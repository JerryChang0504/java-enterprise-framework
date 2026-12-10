package com.juitlearn.example.unit08b;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** 登入與授權的整合測試：完整走過「登入 → 帶 token 呼叫 → 401／403」。 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** JSON 轉換工具。 */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 登入並取得 token。
     *
     * @param username 帳號
     * @param password 密碼
     * @return JWT 字串
     * @throws Exception 請求失敗時
     */
    private String login(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    /** 登入成功要回傳 token 與角色。 */
    @Test
    void loginSucceedsAndReturnsToken() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"user123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    /** 密碼錯誤回 401。 */
    @Test
    void wrongPasswordReturns401() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"wrong-pass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    /** 沒帶 token 呼叫受保護 API 回 401。 */
    @Test
    void noTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/members"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    /** 亂寫的 token 也是 401。 */
    @Test
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/members").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    /** 一般使用者登入後可以查詢。 */
    @Test
    void userCanListMembers() throws Exception {
        String token = login("user", "user123");

        mockMvc.perform(get("/api/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    /** USER 刪除會員要回 403（已登入但權限不足），跟 401 不同。 */
    @Test
    void userCannotDeleteMemberReturns403() throws Exception {
        String token = login("user", "user123");

        mockMvc.perform(delete("/api/members/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    /** ADMIN 可以新增再刪除會員。 */
    @Test
    void adminCanCreateAndDeleteMember() throws Exception {
        String token = login("admin", "admin123");

        String created = mockMvc.perform(post("/api/members").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"測試\",\"email\":\"t@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(delete("/api/members/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    /** 註冊後可以用新帳號登入，角色是 USER；重複註冊回 409。 */
    @Test
    void registerThenLoginAndDuplicateReturns409() throws Exception {
        String json = "{\"username\":\"newbie\",\"password\":\"abc12345\"}";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    /** 搜尋端點：有結果回陣列，沒結果回空陣列。 */
    @Test
    void searchReturnsMatchesOrEmptyList() throws Exception {
        String token = login("user", "user123");

        mockMvc.perform(get("/api/members/search").param("keyword", "wang").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/members/search").param("keyword", "zzz").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
