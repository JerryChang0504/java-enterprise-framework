package com.juitlearn.example.unit06c.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 全域例外處理：統一回傳 {@code {"code": "...", "message": "..."}}。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 查無會員。
     *
     * @param ex 例外
     * @return 404
     */
    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(MemberNotFoundException ex) {
        return body(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
    }

    /**
     * Email 重複。
     *
     * @param ex 例外
     * @return 409
     */
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(DuplicateEmailException ex) {
        return body(HttpStatus.CONFLICT, "DUPLICATE_EMAIL", ex.getMessage());
    }

    /**
     * 請求欄位驗證失敗，或業務規則不允許（例如關鍵字為空）。
     *
     * @param ex 例外
     * @return 400
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, IllegalArgumentException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(Exception ex) {
        return body(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "請求內容不正確");
    }

    /**
     * 組出一致格式的回應。
     *
     * @param status 狀態碼
     * @param code 錯誤代碼
     * @param message 錯誤訊息
     * @return 回應
     */
    private static ResponseEntity<Map<String, String>> body(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of("code", code, "message", message));
    }
}
