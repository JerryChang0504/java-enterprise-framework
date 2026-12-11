package com.juitlearn.example.unit17c.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 全域例外處理：統一回傳 {@code {"code": "...", "message": "..."}} 格式。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 帳號重複等衝突。
     *
     * @param ex 衝突例外
     * @return 409 與錯誤內容
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("code", "CONFLICT", "message", ex.getMessage()));
    }

    /**
     * 查無資料。
     *
     * @param ex 查無資料例外
     * @return 404 與錯誤內容
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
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
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("code", "FORBIDDEN", "message", ex.getMessage()));
    }
}
