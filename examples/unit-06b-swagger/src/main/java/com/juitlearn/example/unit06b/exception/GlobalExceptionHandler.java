package com.juitlearn.example.unit06b.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** 全域例外處理：把例外轉換成一致格式的錯誤回應，而不是讓 Spring 丟出預設的 500 頁面。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 攔截 {@link TaskNotFoundException}，轉換成 404 + 簡單訊息內容。
     *
     * @param ex 查無待辦事項時丟出的例外
     * @return 404 狀態碼與包含錯誤訊息的回應內容
     */
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(TaskNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage()));
    }
}
