package com.juitlearn.capstone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 整合測試：啟動完整的 Spring 容器（H2 profile），用 MockMvc 走過 JWT 登入、授權、結帳與回滾。
 * 各測試使用不同商品或不同 Email，所以彼此不依賴執行順序。
 */
@ExtendWith(OutputCaptureExtension.class)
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

    /** CORS：任何 localhost 埠（Vite 換埠時）可以呼叫，其他網域的來源會被擋（403）。 */
    @Test
    void corsAllowsAnyLocalhostPortButNotOtherSites() throws Exception {
        String body = "{\"email\":\"user@demo.com\",\"password\":\"user1234\"}";
        mvc.perform(post("/api/auth/login").header("Origin", "http://localhost:5175")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").header("Origin", "http://evil.example.com")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    /** 公開的分類清單與依分類篩選商品：「咖啡」只含咖啡豆與濾杯，不含托特包。 */
    @Test
    void publicCategoriesAndFilterProductsByCategory() throws Exception {
        String list = mvc.perform(get("/api/categories")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == '咖啡')]").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        long coffee = json.readTree(list).findValues("id").get(0).asLong();
        String name = json.readTree(list).get(0).get("name").asText();
        assertThat(name).isEqualTo("咖啡");

        mvc.perform(get("/api/products?size=50&category=" + coffee)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.name == '手沖咖啡豆 200g')]").isNotEmpty())
                .andExpect(jsonPath("$.content[?(@.name == '陶瓷濾杯組')].categories.length()").isNotEmpty())
                .andExpect(jsonPath("$.content[?(@.name == '帆布托特包')]").isEmpty());
    }

    /** 分類管理只有 ADMIN：一般會員 403、沒登入 401；名稱重複回 409。 */
    @Test
    void categoryAdminIsAdminOnlyAndNamesAreUnique() throws Exception {
        String body = "{\"name\":\"權限測試\"}";
        mvc.perform(post("/api/admin/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/categories").header("Authorization", bearer("user@demo.com", "user1234"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        String admin = bearer("admin@demo.com", "admin1234");
        mvc.perform(post("/api/admin/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"唯一名稱\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"唯一名稱\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/admin/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    /** 多重標籤與分類管理流程：商品掛兩個標籤、依標籤篩選、改名、刪除分類後商品還在但少一個標籤。 */
    @Test
    void productCanHaveManyTagsAndDeletingCategoryDetachesIt() throws Exception {
        String admin = bearer("admin@demo.com", "admin1234");
        long a = json.readTree(mvc.perform(post("/api/admin/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"標籤甲\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        long b = json.readTree(mvc.perform(post("/api/admin/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"標籤乙\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();

        String created = mvc.perform(post("/api/admin/products").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"多標籤商品\",\"price\":50,\"quantity\":5,\"categoryIds\":[" + a + "," + b + "]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categories.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        long pid = json.readTree(created).get("id").asLong();

        mvc.perform(get("/api/products?category=" + a)).andExpect(jsonPath("$.content[0].name").value("多標籤商品"));
        mvc.perform(get("/api/products?category=" + b)).andExpect(jsonPath("$.content[0].name").value("多標籤商品"));

        mvc.perform(put("/api/admin/categories/" + a).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"標籤甲改\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("標籤甲改"));
        // 改名會同步反映在已掛這個標籤的商品上（商品只存分類 id）
        mvc.perform(get("/api/products/" + pid)).andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[?(@.name == '標籤甲改')]").isNotEmpty())
                .andExpect(jsonPath("$.categories[?(@.name == '標籤甲')]").isEmpty());

        mvc.perform(delete("/api/admin/categories/" + a).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/products/" + pid)).andExpect(status().isOk())
                .andExpect(jsonPath("$.categories.length()").value(1))
                .andExpect(jsonPath("$.categories[0].name").value("標籤乙"));
        mvc.perform(delete("/api/admin/categories/" + a).header("Authorization", admin))
                .andExpect(status().isNotFound());

        // 修改商品時把標籤清空，並引用不存在的分類會回 404
        mvc.perform(put("/api/admin/products/" + pid).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"多標籤商品\",\"price\":50,\"quantity\":5,\"categoryIds\":[]}"))
                .andExpect(jsonPath("$.categories.length()").value(0));
        mvc.perform(put("/api/admin/products/" + pid).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"多標籤商品\",\"price\":50,\"quantity\":5,\"categoryIds\":[999999]}"))
                .andExpect(status().isNotFound());
    }

    /**
     * 從後端 log 取出最後一個重設連結的 token（教學版把連結印在 log，代替寄信）。
     *
     * @param output 目前為止的主控台輸出
     * @return token 原文
     */
    private static String tokenFromLog(CapturedOutput output) {
        Matcher m = Pattern.compile("reset-password\\?token=([A-Za-z0-9_-]+)").matcher(output.getOut());
        String last = null;
        while (m.find()) {
            last = m.group(1);
        }
        assertThat(last).as("log 裡應該有重設連結").isNotNull();
        return last;
    }

    /** 申請重設密碼：Email 有沒有註冊，回應完全一樣（不洩漏帳號是否存在）；只有已註冊的會在 log 留下連結。 */
    @Test
    void forgotPasswordGivesSameAnswerForKnownAndUnknownEmail(CapturedOutput output) throws Exception {
        String known = mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@demo.com\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String unknown = mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody-here@demo.com\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(known).isEqualTo(unknown).doesNotContain("token");
        assertThat(output.getOut()).contains("user@demo.com 的密碼重設連結").doesNotContain("nobody-here@demo.com 的密碼重設連結");
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"不是-email\"}"))
                .andExpect(status().isBadRequest());
    }

    /** 完整流程：申請 → 用 log 裡的 token 設新密碼 → 新密碼可登入、舊密碼不行 → token 只能用一次。 */
    @Test
    void resetPasswordFlowWorksOnceAndInvalidatesOldPassword(CapturedOutput output) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset1@demo.com\",\"password\":\"oldpass1\",\"name\":\"忘記密碼\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"Reset1@Demo.com\"}")).andExpect(status().isOk());
        String token = tokenFromLog(output);

        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"password\":\"newpass1\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset1@demo.com\",\"password\":\"newpass1\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset1@demo.com\",\"password\":\"oldpass1\"}")).andExpect(status().isUnauthorized());
        // token 用過就作廢
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"password\":\"another1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_RESET_TOKEN"));
    }

    /** 亂寫的 token 回 400；密碼太短回 400；再次申請後，前一個連結失效。 */
    @Test
    void invalidTokenShortPasswordAndSupersededLinkAreRejected(CapturedOutput output) throws Exception {
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"not-a-real-token\",\"password\":\"newpass1\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_RESET_TOKEN"));
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"abc\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset2@demo.com\",\"password\":\"oldpass2\",\"name\":\"二次申請\"}"));
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset2@demo.com\"}")).andExpect(status().isOk());
        String first = tokenFromLog(output);
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"reset2@demo.com\"}")).andExpect(status().isOk());
        String second = tokenFromLog(output);
        assertThat(second).isNotEqualTo(first);
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + first + "\",\"password\":\"newpass2\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + second + "\",\"password\":\"newpass2\"}"))
                .andExpect(status().isOk());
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
