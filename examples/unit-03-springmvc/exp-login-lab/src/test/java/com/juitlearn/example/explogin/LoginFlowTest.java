package com.juitlearn.example.explogin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 登入流程整合測試：登入成功／失敗、Session 保護頁面、登出。
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoginFlowTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 首頁顯示登入畫面。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void indexShowsLoginPage() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("login"));
    }

    /**
     * 帳密正確：導向 /welcome，並把使用者名稱存進 Session。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void correctCredentialsRedirectToWelcome() throws Exception {
        mockMvc.perform(post("/login").param("username", "aaa").param("password", "111"))
                .andExpect(redirectedUrl("/welcome"))
                .andExpect(request().sessionAttribute("username", "aaa"));
    }

    /**
     * 密碼錯誤：停留在登入頁並顯示錯誤訊息，Session 內沒有使用者名稱。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void wrongPasswordShowsError() throws Exception {
        mockMvc.perform(post("/login").param("username", "aaa").param("password", "wrong"))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", "帳號或密碼錯誤"))
                .andExpect(request().sessionAttributeDoesNotExist("username"));
    }

    /**
     * 沒登入就直接進 /welcome：被導回首頁。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void welcomeWithoutLoginRedirectsToIndex() throws Exception {
        mockMvc.perform(get("/welcome")).andExpect(redirectedUrl("/"));
    }

    /**
     * 已登入可看到 welcome 頁；登出後 Session 失效，再進 /welcome 又被導回首頁。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void logoutInvalidatesSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "aaa");

        mockMvc.perform(get("/welcome").session(session)).andExpect(view().name("welcome"));

        mockMvc.perform(get("/logout").session(session)).andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/welcome").session(session)).andExpect(redirectedUrl("/"));
    }
}
