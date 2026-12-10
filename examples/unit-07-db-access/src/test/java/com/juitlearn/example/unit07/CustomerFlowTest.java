package com.juitlearn.example.unit07;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.juitlearn.example.unit07.entity.Customer;
import com.juitlearn.example.unit07.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * JdbcTemplate 資料存取整合測試：載入完整容器，資料表與初始資料由 sql/h2 腳本建立。
 */
@SpringBootTest
@AutoConfigureMockMvc
class CustomerFlowTest {

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 以 JdbcTemplate 實作的資料存取物件。 */
    @Autowired
    private CustomerRepository customerRepository;

    /** 啟動時 data.sql 的初始資料要能被 JdbcTemplate 查出來。 */
    @Test
    void seedDataIsLoaded() {
        assertThat(customerRepository.findAll()).extracting(Customer::getName).contains("王小明", "陳小華");
    }

    /**
     * 透過 REST 新增客戶後，GET /customers 能查到。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void restCreateThenList() throws Exception {
        mockMvc.perform(post("/customers").param("name", "測試客戶").param("phone", "0900-000-000"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("新增成功")));

        mockMvc.perform(get("/customers"))
                .andExpect(jsonPath("$[?(@.name=='測試客戶')]").exists());
    }

    /**
     * JSP 畫面：列表頁使用 customerList 這個 View。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webListUsesCustomerListView() throws Exception {
        mockMvc.perform(get("/web/customers")).andExpect(view().name("customerList"));
    }

    /** 刪除一筆不存在的資料不會拋例外（影響筆數為 0）。 */
    @Test
    void deleteMissingRowAffectsNothing() {
        assertThat(customerRepository.deleteById(-1L)).isZero();
    }
}
