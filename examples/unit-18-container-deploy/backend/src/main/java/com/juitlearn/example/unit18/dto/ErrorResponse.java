package com.juitlearn.example.unit18.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 統一錯誤回應格式：{ "code": "...", "message": "..." }。
 */
@Getter
@AllArgsConstructor
public class ErrorResponse {

    /** 機器可判讀的錯誤代碼，例如 PRODUCT_NOT_FOUND。 */
    private String code;

    /** 給人看的錯誤說明。 */
    private String message;
}
