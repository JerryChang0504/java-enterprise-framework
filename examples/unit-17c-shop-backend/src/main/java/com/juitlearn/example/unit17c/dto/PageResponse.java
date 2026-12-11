package com.juitlearn.example.unit17c.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Page;

/**
 * 分頁回應（欄位與前端 unit-17b 約定一致）。
 *
 * @param <T> 內容型別
 */
@Getter
@AllArgsConstructor
public class PageResponse<T> {

    /** 本頁內容。 */
    private List<T> content;

    /** 目前頁碼（從 0 開始）。 */
    private int page;

    /** 每頁筆數。 */
    private int size;

    /** 全部筆數。 */
    private long totalElements;

    /** 總頁數（至少 1）。 */
    private int totalPages;

    /**
     * 由 Spring Data 的 Page 轉換。
     *
     * @param p 查詢結果
     * @param <T> 內容型別
     * @return 分頁回應
     */
    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(),
                Math.max(1, p.getTotalPages()));
    }
}
