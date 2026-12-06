package com.juitlearn.example.unit06.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/** 全域例外處理：把例外轉換成一致格式的錯誤回應，而不是讓 Spring 丟出預設的 500 頁面。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 攔截 {@link MemberNotFoundException}，轉換成 404 + 簡單訊息內容。
     *
     * @param ex 查無會員時丟出的例外
     * @return 404 狀態碼與包含錯誤訊息的回應內容
     */
    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(MemberNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage()));
    }

    /**
     * 攔截 Bean Validation 失敗的例外，把每個欄位的錯誤訊息整理成一個 Map 回傳。
     *
     * @param ex Spring 在 {@code @Valid} 驗證失敗時丟出的例外
     * @return 400 狀態碼與「欄位名稱 -&gt; 錯誤訊息」的對應內容
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}
