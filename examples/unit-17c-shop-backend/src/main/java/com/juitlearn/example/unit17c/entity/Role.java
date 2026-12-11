package com.juitlearn.example.unit17c.entity;

/** 使用者角色；存成 Spring Security 的 {@code ROLE_} 前綴權限。 */
public enum Role {
    /** 一般會員：瀏覽、下單、查自己的訂單。 */
    USER,
    /** 管理員：另可管理商品。 */
    ADMIN
}
