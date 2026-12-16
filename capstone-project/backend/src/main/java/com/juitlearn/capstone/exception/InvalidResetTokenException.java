package com.juitlearn.capstone.exception;

/** 重設密碼的 token 不存在、已使用或已過期時丟出，對應 HTTP 400 INVALID_RESET_TOKEN。 */
public class InvalidResetTokenException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param message 錯誤訊息
     */
    public InvalidResetTokenException(String message) {
        super(message);
    }
}
