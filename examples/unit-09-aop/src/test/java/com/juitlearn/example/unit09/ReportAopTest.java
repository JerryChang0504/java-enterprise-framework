package com.juitlearn.example.unit09;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 整合測試：載入完整 Spring 容器（含 AOP 代理），驗證 API 回應與 @Around 切面的 log。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ReportAopTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 呼叫 /report 會回傳報表文字。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void reportReturnsText() throws Exception {
        mockMvc.perform(get("/report").param("name", "月報"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("報表已產生：月報")));
    }

    /**
     * Service 方法被呼叫時，切面會印出呼叫前與呼叫後（含耗時）的 log。
     *
     * @param output 被捕捉的標準輸出
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void aspectLogsExecutionTime(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/report").param("name", "週報")).andExpect(status().isOk());

        assertThat(output.getOut()).contains("[AOP] 呼叫前：ReportService.generate(..)");
        assertThat(output.getOut()).contains("[AOP] 呼叫後：ReportService.generate(..)，花費");
    }

    /**
     * 缺少必填參數 name 時回 400。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void missingNameReturns400() throws Exception {
        mockMvc.perform(get("/report")).andExpect(status().isBadRequest());
    }
}
