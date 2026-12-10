package com.juitlearn.example.unit18.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.juitlearn.example.unit18.dto.PageResponse;
import com.juitlearn.example.unit18.dto.ProductResponse;
import com.juitlearn.example.unit18.exception.ProductNotFoundException;
import com.juitlearn.example.unit18.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ProductController 切片測試（MockMvc，只載入 Web 層，Service 用假的）。
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 假的 Service。 */
    @MockitoBean
    private ProductService service;

    /** GET 列表回 200 與 JSON 內容。 */
    @Test
    @DisplayName("GET /api/products：200 與分頁 JSON")
    void listOk() throws Exception {
        ProductResponse item = new ProductResponse(1L, "無線滑鼠", "靜音", new BigDecimal("399.00"), 60);
        when(service.list(any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt()))
                .thenReturn(new PageResponse<>(List.of(item), 0, 10, 1, 1));

        mockMvc.perform(get("/api/products").param("keyword", "滑鼠"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("無線滑鼠"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    /** 查無商品回 404 與統一錯誤格式。 */
    @Test
    @DisplayName("GET /api/products/{id}：查無回 404 + PRODUCT_NOT_FOUND")
    void getNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    /** 價格為負數、名稱空白時回 400。 */
    @Test
    @DisplayName("POST /api/products：欄位驗證失敗回 400（邊界情況）")
    void createInvalid() throws Exception {
        String body = "{\"name\":\"\",\"price\":-1,\"quantity\":-5}";

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    /** 合法請求回 201。 */
    @Test
    @DisplayName("POST /api/products：合法請求回 201")
    void createOk() throws Exception {
        when(service.create(any())).thenReturn(
                new ProductResponse(5L, "新商品", null, new BigDecimal("10.00"), 3));
        String body = "{\"name\":\"新商品\",\"price\":10.00,\"quantity\":3}";

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }
}
