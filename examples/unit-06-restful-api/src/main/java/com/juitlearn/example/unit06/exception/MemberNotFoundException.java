package com.juitlearn.example.unit06.exception;

public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(Long id) {
        super("找不到 id=" + id + " 的會員");
    }
}
