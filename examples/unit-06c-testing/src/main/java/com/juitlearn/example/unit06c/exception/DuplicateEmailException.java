package com.juitlearn.example.unit06c.exception;

/** Email 已被使用時丟出，對應 HTTP 409。 */
public class DuplicateEmailException extends RuntimeException {

    /**
     * 建立例外。
     *
     * @param email 重複的 Email
     */
    public DuplicateEmailException(String email) {
        super("Email 已存在：" + email);
    }
}
