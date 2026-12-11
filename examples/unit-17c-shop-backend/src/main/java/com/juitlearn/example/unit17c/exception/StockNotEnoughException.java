package com.juitlearn.example.unit17c.exception;

/** 庫存不足時丟出，對應 HTTP 409 STOCK_NOT_ENOUGH；在 @Transactional 方法中丟出會讓整筆訂單回滾。 */
public class StockNotEnoughException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param message 錯誤訊息
     */
    public StockNotEnoughException(String message) {
        super(message);
    }
}
