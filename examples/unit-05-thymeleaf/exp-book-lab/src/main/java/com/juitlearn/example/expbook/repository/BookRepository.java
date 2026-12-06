package com.juitlearn.example.expbook.repository;

import com.juitlearn.example.expbook.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 書籍的資料存取介面（Repository）。
 * 繼承 {@link JpaRepository} 自動擁有基本 CRUD 方法；另外用方法名稱規則
 * 讓 Spring Data JPA 自動產生「依書名模糊搜尋」的查詢。
 */
public interface BookRepository extends JpaRepository<Book, Long> {
    /**
     * 依書名關鍵字模糊搜尋書籍。
     *
     * @param keyword 書名要包含的關鍵字
     * @return 符合條件的書籍清單
     */
    List<Book> findByNameContaining(String keyword);
}
