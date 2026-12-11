package com.juitlearn.example.unit17c.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 後台新增/修改商品的請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    /** 商品名稱。 */
    @NotBlank
    private String name;

    /** 單價，不可為負。 */
    @NotNull
    @DecimalMin("0")
    private BigDecimal price;

    /** 庫存，不可為負。 */
    @Min(0)
    private int quantity;

    /** 商品說明。 */
    private String description;
}
