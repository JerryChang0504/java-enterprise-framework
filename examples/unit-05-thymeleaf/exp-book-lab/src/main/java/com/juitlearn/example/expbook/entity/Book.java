package com.juitlearn.example.expbook.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * 書籍資料存取物件（Entity），對應資料庫的 book 資料表。
 */
@Entity
public class Book {

    /** 書籍主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 書名。 */
    private String name;
    /** 作者。 */
    private String author;

    /** JPA 要求必須有的無參數建構子，外部不直接使用。 */
    protected Book() {
    }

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

    /**
     * 取得書籍主鍵。
     *
     * @return 書籍 id
     */
    public Long getId() {
        return id;
    }

    /**
     * 取得書名。
     *
     * @return 書名
     */
    public String getName() {
        return name;
    }

    /**
     * 設定書名。
     *
     * @param name 新的書名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 取得作者。
     *
     * @return 作者
     */
    public String getAuthor() {
        return author;
    }

    /**
     * 設定作者。
     *
     * @param author 新的作者
     */
    public void setAuthor(String author) {
        this.author = author;
    }
}
