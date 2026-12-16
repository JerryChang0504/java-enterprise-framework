package com.juitlearn.capstone.dto;

import com.juitlearn.capstone.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 分類回應。 */
@Getter
@AllArgsConstructor
public class CategoryResponse {

    /** 分類 id。 */
    private Long id;

    /** 分類名稱。 */
    private String name;

    /**
     * 由 Entity 轉成回應。
     *
     * @param c 分類 Entity
     * @return 回應物件
     */
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName());
    }
}
