package com.juitlearn.example.expbook.controller;

import com.juitlearn.example.expbook.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 書籍畫面的控制器（Controller），回傳 view 名稱，由 Thymeleaf 渲染成 HTML。
 */
@Controller
public class BookController {

    /** 書籍的業務邏輯層，由容器注入。 */
    private final BookService bookService;

    /**
     * 建構子注入：{@link BookService} 由 Spring 容器建立並傳入。
     *
     * @param bookService 書籍的業務邏輯層
     */
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 顯示書籍列表頁面，可選擇帶關鍵字搜尋。
     *
     * @param keyword 搜尋關鍵字，可為空
     * @param model   放進頁面渲染所需資料的容器
     * @return view 名稱，會解析成 templates/books.html
     */
    @GetMapping("/books")
    String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("books", bookService.search(keyword));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "books";
    }

    /**
     * 處理新增書籍表單送出，完成後重導回列表頁。
     *
     * @param name   書名
     * @param author 作者
     * @return 重導向到 /books
     */
    @PostMapping("/books")
    String create(@RequestParam String name, @RequestParam String author) {
        bookService.create(name, author);
        return "redirect:/books";
    }

    /**
     * 處理更新書籍表單送出，完成後重導回列表頁。
     *
     * @param id     要更新的書籍 id
     * @param name   新書名，可為空代表不更動
     * @param author 新作者，可為空代表不更動
     * @return 重導向到 /books
     */
    @PostMapping("/books/{id}/update")
    String update(@org.springframework.web.bind.annotation.PathVariable Long id,
                  @RequestParam(required = false) String name,
                  @RequestParam(required = false) String author) {
        bookService.update(id, name, author);
        return "redirect:/books";
    }

    /**
     * 刪除指定書籍，完成後重導回列表頁。
     *
     * @param id 要刪除的書籍 id
     * @return 重導向到 /books
     */
    @PostMapping("/books/{id}/delete")
    String delete(@org.springframework.web.bind.annotation.PathVariable Long id) {
        bookService.delete(id);
        return "redirect:/books";
    }
}
