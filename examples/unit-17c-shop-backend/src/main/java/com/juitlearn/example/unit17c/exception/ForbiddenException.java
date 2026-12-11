package com.juitlearn.example.unit17c.exception;

/** 已登入但不可存取該資源（例如看別人的訂單）時丟出，對應 HTTP 403。 */
public class ForbiddenException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param message 錯誤訊息
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
