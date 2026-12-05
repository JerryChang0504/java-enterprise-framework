package com.juitlearn.example.expbook.controller;

import com.juitlearn.example.expbook.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("books", bookService.search(keyword));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "books";
    }

    @PostMapping("/books")
    String create(@RequestParam String name, @RequestParam String author) {
        bookService.create(name, author);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/update")
    String update(@org.springframework.web.bind.annotation.PathVariable Long id,
                  @RequestParam(required = false) String name,
                  @RequestParam(required = false) String author) {
        bookService.update(id, name, author);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    String delete(@org.springframework.web.bind.annotation.PathVariable Long id) {
        bookService.delete(id);
        return "redirect:/books";
    }
}
