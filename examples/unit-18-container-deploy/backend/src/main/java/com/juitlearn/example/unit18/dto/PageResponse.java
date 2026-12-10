package com.juitlearn.example.unit18.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用分頁回應。
 *
 * @param <T> 每筆資料的型別
 */
@Getter
@AllArgsConstructor
public class PageResponse<T> {

    /** 本頁資料。 */
    private List<T> items;

    /** 目前頁碼（從 0 開始）。 */
    private int page;

    /** 每頁筆數。 */
    private int size;

    /** 符合條件的總筆數。 */
    private long totalElements;

    /** 總頁數。 */
    private int totalPages;
}
