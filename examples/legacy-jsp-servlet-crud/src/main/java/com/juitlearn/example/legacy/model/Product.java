package com.juitlearn.example.legacy.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品資料物件，對應資料庫的 product 資料表。
 * 這裡沒有 JPA {@code @Entity}（這個專案不用 Spring Data JPA，資料存取都靠
 * {@link com.juitlearn.example.legacy.dao.ProductDao} 手寫 JDBC），純粹是一個
 * 裝資料用的 POJO，所以直接用 Lombok {@code @Getter}/{@code @Setter} 一次到位，
 * 不像 unit-04-layering-jpa 的 Entity 要避開 {@code @Data} 的 equals/hashCode 陷阱。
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
