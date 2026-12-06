package com.juitlearn.example.expbook.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 書籍資料存取物件（Entity），對應資料庫的 book 資料表。
 * 改用 Lombok 的 {@code @Getter}／{@code @Setter} 自動產生存取方法；JPA
 * 要求的無參數建構子由 {@code @NoArgsConstructor} 產生（權限設為
 * protected，外部不直接使用）。Entity 故意不用 {@code @Data}：它一併產生
 * 的 equals/hashCode 在 JPA 延遲載入關聯時容易誤判，詳見
 * docs/unit-03b-lombok 的說明。
 */
@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

    /** 書籍主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 書名。 */
    private String name;
    /** 作者。 */
    private String author;

    /**
     * 建立一筆新的書籍資料。
     *
     * @param name   書名
     * @param author 作者
     */
    public Book(String name, String author) {
        this.name = name;
        this.author = author;
    }
}
