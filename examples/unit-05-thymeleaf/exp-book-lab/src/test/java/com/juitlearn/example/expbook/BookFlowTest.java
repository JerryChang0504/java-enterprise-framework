package com.juitlearn.example.expbook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.juitlearn.example.expbook.entity.Book;
import com.juitlearn.example.expbook.service.BookService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 書籍管理（Thymeleaf + JPA）整合測試：新增、搜尋、修改、刪除。
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookFlowTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 書籍服務，用來準備與檢查資料。 */
    @Autowired
    private BookService bookService;

    /**
     * 新增書籍後導回列表，列表頁 HTML 看得到新書。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void createThenShowInList() throws Exception {
        mockMvc.perform(post("/books").param("name", "測試之書").param("author", "某作者"))
                .andExpect(redirectedUrl("/books"));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("測試之書")));
    }

    /** 關鍵字搜尋只回傳名稱含關鍵字的書；沒有關鍵字則回傳全部。 */
    @Test
    void searchFiltersByName() {
        bookService.create("搜尋專用 Alpha", "甲");
        bookService.create("搜尋專用 Beta", "乙");

        assertThat(bookService.search("Alpha")).extracting(Book::getName).containsExactly("搜尋專用 Alpha");
        assertThat(bookService.search(null)).hasSizeGreaterThanOrEqualTo(2);
        assertThat(bookService.search("   ")).hasSizeGreaterThanOrEqualTo(2);
    }

    /**
     * 修改時，空白欄位不會覆蓋原值（只更新有填的欄位）。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void updateIgnoresBlankFields() throws Exception {
        bookService.create("修改前", "原作者");
        Long id = bookService.search("修改前").get(0).getId();

        mockMvc.perform(post("/books/" + id + "/update").param("name", "修改後").param("author", ""))
                .andExpect(redirectedUrl("/books"));

        Book updated = bookService.search("修改後").get(0);
        assertThat(updated.getAuthor()).isEqualTo("原作者");
    }

    /**
     * 刪除後書籍不再出現。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void deleteRemovesBook() throws Exception {
        bookService.create("即將刪除", "某人");
        Long id = bookService.search("即將刪除").get(0).getId();

        mockMvc.perform(post("/books/" + id + "/delete")).andExpect(redirectedUrl("/books"));

        assertThat(bookService.search("即將刪除")).isEmpty();
    }
}
