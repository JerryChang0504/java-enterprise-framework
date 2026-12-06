package com.juitlearn.example.unit05.service;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 品項清單的業務邏輯層。本範例重點是 Thymeleaf 語法，所以資料直接寫死在這裡，
 * 不連資料庫；Controller 只負責把清單丟給樣板。
 */
@Service
public class ItemService {

    /**
     * 取得固定的品項清單。
     *
     * @return 品項名稱清單
     */
    public List<String> findAll() {
        return List.of("筆記本", "鍵盤", "滑鼠");
    }
}
