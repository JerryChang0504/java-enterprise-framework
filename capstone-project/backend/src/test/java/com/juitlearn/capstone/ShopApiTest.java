package com.juitlearn.capstone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 整合測試：啟動完整的 Spring 容器（H2 profile），用 MockMvc 走過 JWT 登入、授權、結帳與回滾。
 * 各測試使用不同商品或不同 Email，所以彼此不依賴執行順序。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ShopApiTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mvc;

    /** JSON 轉換工具。 */
    @Autowired
    private ObjectMapper json;

    /**
     * 登入並取得 Authorization 標頭值。
     *
     * @param email 帳號
     * @param password 密碼
     * @return 「Bearer xxx」
     * @throws Exception 請求失敗時
     */
    private String bearer(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    /**
     * 讀取某商品目前庫存（公開 API）。
     *
     * @param id 商品 id
     * @return 庫存
     * @throws Exception 請求失敗時
     */
    private int stockOf(long id) throws Exception {
        String body = mvc.perform(get("/api/products/" + id)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("quantity").asInt();
    }

    /**
     * 組出只有一個品項的結帳 JSON。
     *
     * @param productId 商品 id
     * @param qty 數量
     * @return JSON 字串
     */
    private String order(long productId, int qty) {
        return "{\"items\":[{\"productId\":" + productId + ",\"quantity\":" + qty + "}]}";
    }

    /** Email 只有大小寫不同時，視為同一個帳號，註冊回 409。 */
    @Test
    void registerTreatsEmailCaseInsensitively() throws Exception {
        String reg = "{\"email\":\"%s\",\"password\":\"pass1234\",\"name\":\"大小寫\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(reg.formatted("Case.Test@demo.com"))).andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(reg.formatted("case.test@DEMO.com"))).andExpect(status().isConflict());
    }

    /** Authorization 的認證方案名稱不分大小寫：小寫 bearer 也能通過。 */
    @Test
    void lowercaseBearerSchemeIsAccepted() throws Exception {
        String token = bearer("user@demo.com", "user1234").substring("Bearer ".length());
        mvc.perform(get("/api/orders").header("Authorization", "bearer " + token))
                .andExpect(status().isOk());
    }

    /** 登入成功回 token 與會員資訊（不含密碼）。 */
    @Test
    void loginSucceeds() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@demo.com\",\"password\":\"user1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());
    }

    /** 密碼錯誤回 401。 */
    @Test
    void wrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@demo.com\",\"password\":\"nope-nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("BAD_CREDENTIALS"));
    }

    /** 註冊成功回 201，同 Email 再註冊回 409。 */
    @Test
    void registerThenDuplicateReturns409() throws Exception {
        String body = "{\"name\":\"新人\",\"email\":\"new@demo.com\",\"password\":\"abcdef\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        bearer("new@demo.com", "abcdef");
    }

    /**
     * 商品列表不需要登入，且不含下架商品。
     * 不比對總筆數：其他測試類別共用同一個 H2，可能已新增或下架商品，筆數會隨執行順序變動。
     */
    @Test
    void productListIsPublicAndHidesOffline() throws Exception {
        mvc.perform(get("/api/products?size=50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.name == '舊款杯墊（已下架）')]").isEmpty())
                .andExpect(jsonPath("$.content[?(@.name == '帆布托特包')]").isNotEmpty());
    }

    /** 關鍵字搜尋。 */
    @Test
    void searchByKeyword() throws Exception {
        mvc.perform(get("/api/products?keyword=托特"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("帆布托特包"));
    }

    /** 下架商品詳情視為 404。 */
    @Test
    void offlineProductDetailIs404() throws Exception {
        mvc.perform(get("/api/products/6")).andExpect(status().isNotFound());
    }

    /** 登入失敗（帳號不存在、密碼錯誤）與成功都會留下紀錄，ADMIN 可查、可依成功/失敗與 Email 篩選。 */
    @Test
    void loginAttemptsAreLoggedAndAdminCanQuery() throws Exception {
        String body = "{\"email\":\"%s\",\"password\":\"%s\"}";
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted("ghost.log@demo.com", "whatever1"))).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted("user@demo.com", "wrong-pass"))).andExpect(status().isUnauthorized());
        String admin = bearer("admin@demo.com", "admin1234");

        mvc.perform(get("/api/admin/login-logs?success=false&email=ghost.log").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].reason").value("UNKNOWN_EMAIL"))
                .andExpect(jsonPath("$.content[0].success").value(false));
        mvc.perform(get("/api/admin/login-logs?success=false&email=user@demo.com").header("Authorization", admin))
                .andExpect(jsonPath("$.content[0].reason").value("BAD_PASSWORD"));
        mvc.perform(get("/api/admin/login-logs?success=true&email=admin@demo.com").header("Authorization", admin))
                .andExpect(jsonPath("$.content[0].success").value(true))
                .andExpect(jsonPath("$.content[0].reason").doesNotExist());
    }

    /** 登入紀錄只有 ADMIN 能查：一般會員 403、沒登入 401。 */
    @Test
    void loginLogsAreAdminOnly() throws Exception {
        mvc.perform(get("/api/admin/login-logs").header("Authorization", bearer("user@demo.com", "user1234")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/login-logs")).andExpect(status().isUnauthorized());
    }

    /** 沒帶 token 查訂單回 401。 */
    @Test
    void ordersWithoutTokenReturn401() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    /** 一般會員打後台 API 回 403（已登入但權限不足）。 */
    @Test
    void userCannotCallAdminApi() throws Exception {
        mvc.perform(get("/api/admin/products").header("Authorization", bearer("user@demo.com", "user1234")))
                .andExpect(status().isForbidden());
    }

    /** 管理員可以下架商品，之後公開詳情變 404。 */
    @Test
    void adminCanTakeProductOffline() throws Exception {
        mvc.perform(patch("/api/admin/products/2/online").header("Authorization", bearer("admin@demo.com", "admin1234"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"online\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.online").value(false));
        mvc.perform(get("/api/products/2")).andExpect(status().isNotFound());
    }

    /** 結帳成功：回 201、庫存減少、出現在我的訂單。 */
    @Test
    void checkoutSucceedsAndReducesStock() throws Exception {
        String auth = bearer("user@demo.com", "user1234");
        int before = stockOf(4);

        mvc.perform(post("/api/orders").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(order(4, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(720.0));

        assertThat(stockOf(4)).isEqualTo(before - 2);
        mvc.perform(get("/api/orders").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].items[0].productName").value("帆布托特包"));
    }

    /** 庫存不足回 409，而且同一張訂單裡「前面已扣的庫存」要一併回滾。 */
    @Test
    void insufficientStockReturns409AndRollsBackEverything() throws Exception {
        String auth = bearer("user@demo.com", "user1234");
        int stock1 = stockOf(1);
        String twoLines = "{\"items\":[{\"productId\":1,\"quantity\":1},{\"productId\":3,\"quantity\":99}]}";

        mvc.perform(post("/api/orders").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(twoLines))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STOCK_NOT_ENOUGH"));

        assertThat(stockOf(1)).isEqualTo(stock1);
    }

    /** 不能查看別人的訂單（403）。 */
    @Test
    void cannotReadOthersOrder() throws Exception {
        String user = bearer("user@demo.com", "user1234");
        String created = mvc.perform(post("/api/orders").header("Authorization", user)
                        .contentType(MediaType.APPLICATION_JSON).content(order(4, 1)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        mvc.perform(get("/api/orders/" + id).header("Authorization", bearer("admin@demo.com", "admin1234")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/orders/" + id).header("Authorization", user)).andExpect(status().isOk());
    }

    /** 管理員看得到所有會員的訂單（含下單會員）；一般會員打這支回 403、未登入回 401。 */
    @Test
    void adminSeesAllOrdersButUserCannot() throws Exception {
        String user = bearer("user@demo.com", "user1234");
        String created = mvc.perform(post("/api/orders").header("Authorization", user)
                        .contentType(MediaType.APPLICATION_JSON).content(order(4, 1)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        mvc.perform(get("/api/admin/orders").header("Authorization", bearer("admin@demo.com", "admin1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].userEmail").value("user@demo.com"))
                .andExpect(jsonPath("$[0].items[0].productName").value("帆布托特包"));
        mvc.perform(get("/api/admin/orders").header("Authorization", user)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/orders")).andExpect(status().isUnauthorized());
    }

    /** 版本資訊是公開的，且一定有 version 與 commit 欄位。 */
    @Test
    void versionEndpointIsPublic() throws Exception {
        mvc.perform(get("/api/version"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").isNotEmpty())
                .andExpect(jsonPath("$.commit").isNotEmpty());
    }
}
