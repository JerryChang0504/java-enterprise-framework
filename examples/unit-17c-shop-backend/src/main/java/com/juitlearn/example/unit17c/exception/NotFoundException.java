package com.juitlearn.example.unit17c.exception;

/** 查無資料時丟出，對應 HTTP 404。 */
public class NotFoundException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param message 錯誤訊息
     */
    public NotFoundException(String message) {
        super(message);
    }
}
