package com.juitlearn.example.unit07.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 客戶資料的純 POJO（非 JPA Entity）。
 * 本單元用 JdbcTemplate 手動對應資料列到這個物件，不透過 ORM 自動映射。
 * 不是 JPA Entity，沒有延遲載入關聯的顧慮，但保留只用 {@code @Getter}
 * （不加 {@code @Setter}）的寫法，呼應原本「建立後不可變更」的設計。
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    /** 客戶主鍵（由資料庫自動遞增產生）。 */
    private Long id;

    /** 客戶姓名。 */
    private String name;

    /** 客戶電話。 */
    private String phone;
}
