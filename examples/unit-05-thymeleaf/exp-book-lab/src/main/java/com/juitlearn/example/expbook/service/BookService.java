package com.juitlearn.example.expbook.service;

import com.juitlearn.example.expbook.entity.Book;
import com.juitlearn.example.expbook.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 書籍的業務邏輯層（Service），包夾在 Controller 與 Repository 之間。
 */
@Service
public class BookService {

    /** 書籍的資料存取介面，由容器注入。 */
    private final BookRepository bookRepository;

    /**
     * 建構子注入：{@link BookRepository} 由 Spring 容器建立並傳入。
     *
     * @param bookRepository 書籍的資料存取介面
     */
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * 依關鍵字搜尋書籍；關鍵字空白時回傳全部書籍。
     *
     * @param keyword 書名要包含的關鍵字，可為 null 或空白
     * @return 符合條件的書籍清單
     */
    public List<Book> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository.findByNameContaining(keyword);
    }

    /**
     * 新增一筆書籍。
     *
     * @param name   書名
     * @param author 作者
     */
    public void create(String name, String author) {
        bookRepository.save(new Book(name, author));
    }

    /**
     * 部分更新：欄位留空就保留原值，不覆蓋成空字串。
     *
     * @param id     要更新的書籍 id
     * @param name   新書名，留空則不更動
     * @param author 新作者，留空則不更動
     */
    public void update(Long id, String name, String author) {
        bookRepository.findById(id).ifPresent(book -> {
            if (name != null && !name.isBlank()) {
                book.setName(name);
            }
            if (author != null && !author.isBlank()) {
                book.setAuthor(author);
            }
            bookRepository.save(book);
        });
    }

    /**
     * 依 id 刪除書籍。
     *
     * @param id 要刪除的書籍 id
     */
    public void delete(Long id) {
        bookRepository.deleteById(id);
    }
}
