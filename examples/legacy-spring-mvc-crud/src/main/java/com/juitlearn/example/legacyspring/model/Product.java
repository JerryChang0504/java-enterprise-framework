package com.juitlearn.example.legacyspring.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品資料物件，對應資料庫的 product 資料表。
 * 這裡沒有 JPA {@code @Entity}（這個專案用 Spring JdbcTemplate 手動 mapping，
 * 不是 Spring Data JPA），純粹是一個裝資料用的 POJO，所以直接用 Lombok
 * {@code @Getter}/{@code @Setter} 一次到位，跟 legacy-jsp-servlet-crud 的
 * {@code Product} 用途完全相同，只是換了一個套件、換一種方式被存取。
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /** 商品主鍵，對應資料表的自動遞增欄位；新增時不用設定，由資料庫產生。 */
    private Long id;

    /** 商品名稱。 */
    private String name;

    /** 商品價格。 */
    private Double price;
}
