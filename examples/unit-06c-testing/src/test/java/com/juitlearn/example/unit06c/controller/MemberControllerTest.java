package com.juitlearn.example.unit06c.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.juitlearn.example.unit06c.entity.Member;
import com.juitlearn.example.unit06c.exception.DuplicateEmailException;
import com.juitlearn.example.unit06c.exception.MemberNotFoundException;
import com.juitlearn.example.unit06c.service.MemberService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** MemberController 的切片測試：只啟動 Web 層，Service 用假的，驗證狀態碼與 JSON 格式。 */
@WebMvcTest(MemberController.class)
class MemberControllerTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 假的 Service（取代真正的邏輯）。 */
    @MockitoBean
    private MemberService service;

    /** 有結果時回 200 與 JSON 陣列。 */
    @Test
    @DisplayName("GET /search：有結果回 200 與 JSON 陣列")
    void searchReturnsJsonArray() throws Exception {
        when(service.search("wang")).thenReturn(List.of(new Member(1L, "王小明", "wang@example.com")));

        mockMvc.perform(get("/api/members/search").param("keyword", "wang"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("wang@example.com"));
    }

    /** 查無資料時回 200 與空陣列（不是 404）。 */
    @Test
    @DisplayName("GET /search：查無資料回 200 與空陣列，不是 404")
    void searchReturnsEmptyArray() throws Exception {
        when(service.search("zzz")).thenReturn(List.of());

        mockMvc.perform(get("/api/members/search").param("keyword", "zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /** 缺少 keyword 參數回 400。 */
    @Test
    @DisplayName("GET /search：缺少 keyword 回 400")
    void searchWithoutKeywordReturns400() throws Exception {
        mockMvc.perform(get("/api/members/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    /** 查無會員回 404 與統一錯誤格式。 */
    @Test
    @DisplayName("GET /{id}：查無會員回 404 與統一錯誤格式")
    void getMissingReturns404() throws Exception {
        when(service.getById(9L)).thenThrow(new MemberNotFoundException(9L));

        mockMvc.perform(get("/api/members/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    /** 新增成功回 201。 */
    @Test
    @DisplayName("POST：新增成功回 201")
    void createReturns201() throws Exception {
        when(service.create(any())).thenReturn(new Member(3L, "Alice", "a@example.com"));

        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"a@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));
    }

    /** Email 格式錯誤在 Controller 層就被擋下，回 400（Service 根本不會被呼叫）。 */
    @Test
    @DisplayName("POST：Email 格式錯誤回 400")
    void createWithInvalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    /** Email 重複回 409。 */
    @Test
    @DisplayName("POST：Email 重複回 409")
    void createDuplicateReturns409() throws Exception {
        when(service.create(any())).thenThrow(new DuplicateEmailException("a@example.com"));

        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"a@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
    }
}
