package com.juitlearn.example.unit17c;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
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

/** 例外處理與 log 的測試：非預期錯誤回 500 + 追蹤碼、不洩漏內部細節，且 log 裡查得到同一個追蹤碼。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@ExtendWith(OutputCaptureExtension.class)
class ErrorHandlingTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mvc;

    /** JSON 轉換工具。 */
    @Autowired
    private ObjectMapper json;

    /**
     * 以示範帳號登入。
     *
     * @return 「Bearer xxx」
     * @throws Exception 請求失敗時
     */
    private String bearer() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@demo.com\",\"password\":\"user1234\"}"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    /** 非預期例外：回 500、有追蹤碼、訊息不含內部細節；log 有 ERROR、堆疊與同一個追蹤碼。 */
    @Test
    void unexpectedErrorReturns500WithTraceIdAndIsLogged(CapturedOutput output) throws Exception {
        String auth = bearer();

        var result = mvc.perform(get("/api/test/boom").header("Authorization", auth))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andReturn().getResponse();

        String traceId = json.readTree(result.getContentAsString()).get("traceId").asText();
        assertThat(result.getContentAsString()).doesNotContain("secret-internal-detail");
        assertThat(result.getHeader("X-Trace-Id")).isEqualTo(traceId);
        assertThat(output.getAll()).contains("secret-internal-detail").contains("[" + traceId + "]")
                .contains("IllegalStateException");
    }

    /** JSON 格式壞掉回 400，不是 500。 */
    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    /** 沒有這個路徑回 404（不被兜底處理誤判成 500）。 */
    @Test
    void unknownPathReturns404() throws Exception {
        mvc.perform(get("/api/no-such-path").header("Authorization", bearer()))
                .andExpect(status().isNotFound());
    }

    /** 每個回應都帶追蹤碼標頭；業務錯誤（401）會留下 WARN 存取紀錄。 */
    @Test
    void everyResponseHasTraceIdHeaderAndWarnsOnClientError(CapturedOutput output) throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized())
                .andExpect(header().exists("X-Trace-Id"));
        assertThat(output.getAll()).contains("WARN").contains("GET /api/orders -> 401");
    }
}
