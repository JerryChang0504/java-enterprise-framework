package com.juitlearn.example.unit18.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 新增商品的請求內容（含驗證規則）。
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "新增商品請求")
public class ProductRequest {

    /** 商品名稱，必填，最長 100 字。 */
    @NotBlank(message = "商品名稱不可空白")
    @Size(max = 100, message = "商品名稱最長 100 字")
    @Schema(example = "無線滑鼠")
    private String name;

    /** 商品說明，選填，最長 500 字。 */
    @Size(max = 500, message = "商品說明最長 500 字")
    @Schema(example = "2.4G 靜音無線滑鼠")
    private String description;

    /** 商品單價，必填，不可小於 0。 */
    @NotNull(message = "價格必填")
    @DecimalMin(value = "0.00", message = "價格不可為負數")
    @Schema(example = "399.00")
    private BigDecimal price;

    /** 庫存數量，不可為負數。 */
    @Min(value = 0, message = "庫存不可為負數")
    @Schema(example = "20")
    private int quantity;
}
