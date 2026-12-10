package com.juitlearn.example.unit18.exception;

/**
 * 查無指定商品時拋出，由 {@link GlobalExceptionHandler} 轉成 404。
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param id 查不到的商品主鍵
     */
    public ProductNotFoundException(Long id) {
        super("找不到商品，id=" + id);
    }
}
