package com.juitlearn.example.unit17c.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 結帳請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    /** 購買品項，至少一項。 */
    @NotEmpty
    @Valid
    private List<Line> items;

    /** 單一購買品項。 */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Line {

        /** 商品 id。 */
        @NotNull
        private Long productId;

        /** 購買數量，至少 1。 */
        @Min(1)
        private int quantity;
    }
}
