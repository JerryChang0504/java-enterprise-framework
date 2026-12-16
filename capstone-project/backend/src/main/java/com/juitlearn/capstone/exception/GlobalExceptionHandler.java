package com.juitlearn.capstone.exception;

import com.juitlearn.capstone.config.TraceLogFilter;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 全域例外處理：統一回傳 {@code {"code": "...", "message": "..."}} 格式。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 錯誤紀錄用的 logger。 */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    /**
     * 帳號重複等衝突。
     *
     * @param ex 衝突例外
     * @return 409 與錯誤內容
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ConflictException ex) {
        log.warn("資料衝突：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("code", "CONFLICT", "message", ex.getMessage()));
    }

    /**
     * 重設密碼的 token 無效或過期。
     *
     * @param ex 無效 token 例外
     * @return 400 與錯誤內容
     */
    @ExceptionHandler(InvalidResetTokenException.class)
    public ResponseEntity<Map<String, String>> handleInvalidResetToken(InvalidResetTokenException ex) {
        log.warn("重設密碼失敗：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("code", "INVALID_RESET_TOKEN", "message", ex.getMessage()));
    }

    /**
     * 查無資料。
     *
     * @param ex 查無資料例外
     * @return 404 與錯誤內容
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        log.warn("查無資料：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("code", "NOT_FOUND", "message", ex.getMessage()));
    }

    /**
     * 請求內容驗證失敗。
     *
     * @param ex 驗證例外
     * @return 400 與錯誤內容
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("驗證失敗：{}", ex.getMessage());
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage())
                .findFirst().orElse("請求內容不正確");
        return ResponseEntity.badRequest().body(Map.of("code", "VALIDATION_ERROR", "message", message));
    }

    /**
     * 庫存不足。
     *
     * @param ex 庫存不足例外
     * @return 409 與錯誤內容
     */
    @ExceptionHandler(StockNotEnoughException.class)
    public ResponseEntity<Map<String, String>> handleStock(StockNotEnoughException ex) {
        log.warn("庫存不足：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("code", "STOCK_NOT_ENOUGH", "message", ex.getMessage()));
    }

    /**
     * 存取他人資源。
     *
     * @param ex 禁止存取例外
     * @return 403 與錯誤內容
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(ForbiddenException ex) {
        log.warn("禁止存取：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("code", "FORBIDDEN", "message", ex.getMessage()));
    }

    /**
     * 請求本文不是合法 JSON 或型別錯誤。
     *
     * @param ex 讀取失敗例外
     * @return 400 與錯誤內容
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadable(HttpMessageNotReadableException ex) {
        log.warn("請求內容無法解析：{}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("code", "BAD_REQUEST", "message", "請求內容格式不正確"));
    }

    /**
     * 最後一道防線：沒被上面攔到的非預期例外。
     * 完整堆疊寫進 log（含追蹤碼），但回給前端的訊息不含任何內部細節，只給追蹤碼讓使用者回報。
     * Spring 自己已有狀態碼的例外（例如 404 找不到路徑、405 方法不對）照原狀態碼回；
     * 安全相關例外交還給 Spring Security 處理（回 401／403），不能在這裡吞掉。
     *
     * @param ex 非預期例外
     * @return 500（或 Spring 例外原本的狀態碼）與錯誤內容
     * @throws Exception 安全例外原樣丟出，由 Spring Security 處理
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
            throw ex;
        }
        String traceId = MDC.get(TraceLogFilter.TRACE_ID);
        if (ex instanceof ErrorResponse er) {
            log.warn("Spring 例外 {}：{}", er.getStatusCode(), ex.getMessage());
            return ResponseEntity.status(er.getStatusCode())
                    .body(Map.of("code", "HTTP_" + er.getStatusCode().value(), "message", "請求無法處理"));
        }
        log.error("非預期例外", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "code", "INTERNAL_ERROR",
                "message", "系統發生錯誤，請稍後再試",
                "traceId", traceId == null ? "" : traceId));
    }
}
