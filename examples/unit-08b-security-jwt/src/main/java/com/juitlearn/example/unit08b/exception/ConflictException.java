package com.juitlearn.example.unit08b.exception;

/** 資料衝突（例如帳號重複）時丟出，對應 HTTP 409。 */
public class ConflictException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param message 錯誤訊息
     */
    public ConflictException(String message) {
        super(message);
    }
}
