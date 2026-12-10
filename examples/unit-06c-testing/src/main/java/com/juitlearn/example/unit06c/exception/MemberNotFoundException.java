package com.juitlearn.example.unit06c.exception;

/** 查無會員時丟出，對應 HTTP 404。 */
public class MemberNotFoundException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param id 查不到的會員主鍵
     */
    public MemberNotFoundException(Long id) {
        super("查無會員 id=" + id);
    }
}
