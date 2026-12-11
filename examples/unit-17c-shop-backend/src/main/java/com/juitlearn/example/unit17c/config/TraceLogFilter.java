package com.juitlearn.example.unit17c.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 每個請求最先經過的 Filter：產生 8 碼「追蹤碼」(traceId) 放進 MDC（log 每一行都會帶），
 * 同時寫到回應標頭 {@code X-Trace-Id}，並在請求結束時記一行「方法 路徑 狀態碼 耗時」。
 * 使用者回報錯誤時給你追蹤碼，就能在 log 檔裡把那一次請求的所有紀錄找出來。
 * 注意：只記方法與路徑，不記請求內容與 Authorization，避免密碼、token 寫進 log。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceLogFilter extends OncePerRequestFilter {

    /** 存取紀錄用的 logger。 */
    private static final Logger log = LoggerFactory.getLogger("access");

    /** MDC 與回應標頭使用的名稱。 */
    public static final String TRACE_ID = "traceId";

    /**
     * 產生追蹤碼、放行請求、結束後記錄存取紀錄。
     *
     * @param request HTTP 請求
     * @param response HTTP 回應
     * @param chain 後續過濾鏈
     * @throws ServletException Servlet 錯誤
     * @throws IOException IO 錯誤
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put(TRACE_ID, traceId);
        response.setHeader("X-Trace-Id", traceId);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            int status = response.getStatus();
            String line = request.getMethod() + " " + request.getRequestURI() + " -> " + status
                    + " (" + (System.currentTimeMillis() - start) + " ms)";
            if (status >= 500) {
                log.error(line);
            } else if (status >= 400) {
                log.warn(line);
            } else {
                log.info(line);
            }
            MDC.remove(TRACE_ID);
        }
    }
}
