package com.juitlearn.example.unit08.service;

/**
 * 轉帳過程中發生的業務例外（例如餘額不足、模擬中途失敗）。
 * 丟出這個例外時，{@code @Transactional} 會觸發整筆交易的 rollback。
 */
public class TransferException extends RuntimeException {

    /**
     * 建立例外並附上說明訊息。
     *
     * @param message 失敗原因說明
     */
    public TransferException(String message) {
        super(message);
    }
}
