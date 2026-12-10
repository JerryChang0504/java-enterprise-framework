package com.juitlearn.example.unit08b.entity;

/** 使用者角色；存成 Spring Security 的 {@code ROLE_} 前綴權限。 */
public enum Role {
    /** 一般使用者：可查詢會員。 */
    USER,
    /** 管理員：可新增、刪除會員。 */
    ADMIN
}
