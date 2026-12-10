package com.juitlearn.example.unit04;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.juitlearn.example.unit04.entity.Product;
import com.juitlearn.example.unit04.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Controller → Service → Repository → H2 的整合測試（載入完整 Spring 容器，用 MockMvc 發請求）。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductFlowTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 商品服務，用來直接準備或檢查資料。 */
    @Autowired
    private ProductService productService;

    /**
     * REST：新增商品後，GET /products 能查到該商品。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void restCreateThenList() throws Exception {
        mockMvc.perform(post("/products").param("name", "測試耳機").param("price", "1200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("測試耳機"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='測試耳機')]").exists());
    }

    /**
     * JSP 畫面：列表頁使用 productList 這個 View，並把商品放進 Model。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webListUsesProductListView() throws Exception {
        mockMvc.perform(get("/web/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("productList"))
                .andExpect(model().attributeExists("products"));
    }

    /**
     * JSP 畫面：新增表單頁使用 productForm。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webNewFormUsesProductFormView() throws Exception {
        mockMvc.perform(get("/web/products/new")).andExpect(view().name("productForm"));
    }

    /**
     * JSP 畫面：送出表單後導回列表，資料確實寫進資料庫。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webCreateRedirectsAndPersists() throws Exception {
        mockMvc.perform(post("/web/products").param("name", "表單商品").param("price", "300"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/products"));

        assertThat(productService.listAll()).extracting(Product::getName).contains("表單商品");
    }

    /**
     * JSP 畫面：刪除商品後導回列表，且商品已從資料庫消失。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webDeleteRemovesProduct() throws Exception {
        Product saved = productService.create("待刪除", 1.0);

        mockMvc.perform(post("/web/products/" + saved.getId() + "/delete"))
                .andExpect(redirectedUrl("/web/products"));

        assertThat(productService.listAll()).extracting(Product::getId).doesNotContain(saved.getId());
    }
}
