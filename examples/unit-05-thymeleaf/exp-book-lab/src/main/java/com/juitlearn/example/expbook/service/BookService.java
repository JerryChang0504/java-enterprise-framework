package com.juitlearn.example.expbook.service;

import com.juitlearn.example.expbook.entity.Book;
import com.juitlearn.example.expbook.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository.findByNameContaining(keyword);
    }

    public void create(String name, String author) {
        bookRepository.save(new Book(name, author));
    }

    /** 部分更新：欄位留空就保留原值，不覆蓋成空字串。 */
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

    public void delete(Long id) {
        bookRepository.deleteById(id);
    }
}
