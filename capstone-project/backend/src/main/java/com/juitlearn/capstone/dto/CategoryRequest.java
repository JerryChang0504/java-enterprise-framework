package com.juitlearn.capstone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 後台新增/修改分類的請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    /** 分類名稱（最多 30 字）。 */
    @NotBlank
    @Size(max = 30)
    private String name;
}
