package com.juitlearn.example.legacyspring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.juitlearn.example.legacyspring.controller.ProductController;
import com.juitlearn.example.legacyspring.model.Product;
import com.juitlearn.example.legacyspring.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 傳統 Spring（XML 設定）的測試：用 applicationContext.xml 建出容器，
 * 驗證 Service 與 Controller 的 CRUD（資料庫是 H2 記憶體資料庫，不需要啟動 Tomcat）。
 */
class ProductCrudTest {

    /** 由 applicationContext.xml 建立的根容器。 */
    private ClassPathXmlApplicationContext context;

    /** 容器中的商品服務。 */
    private ProductService service;

    /** 以容器中的 Service 組成的 Controller（standalone 模式測試 Web 層）。 */
    private MockMvc mockMvc;

    /** 每個測試前建立新容器、重建資料表，確保測試之間互不影響。 */
    @BeforeEach
    void setUp() {
        System.setProperty("spring.profiles.active", "h2");
        context = new ClassPathXmlApplicationContext("applicationContext.xml");
        JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
        jdbc.execute("DROP TABLE IF EXISTS product");
        jdbc.execute("CREATE TABLE product (id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, price DOUBLE)");
        service = context.getBean(ProductService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(service)).build();
    }

    /** 每個測試後關閉容器。 */
    @AfterEach
    void tearDown() {
        context.close();
    }

    /**
     * 建立測試用商品。
     *
     * @param name  商品名稱
     * @param price 單價
     * @return 商品物件
     */
    private Product product(String name, double price) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        return p;
    }

    /** XML 掃描能建立並注入 Service → Dao → JdbcTemplate 這條依賴鏈。 */
    @Test
    void containerWiresServiceAndDao() {
        assertThat(service).isNotNull();
        assertThat(service.findAll()).isEmpty();
    }

    /** 新增、修改、刪除一筆商品。 */
    @Test
    void createUpdateDelete() {
        service.create(product("鍵盤", 1990));
        Product saved = service.findAll().get(0);
        assertThat(saved.getName()).isEqualTo("鍵盤");

        saved.setName("機械鍵盤");
        service.update(saved);
        assertThat(service.findById(saved.getId()).getName()).isEqualTo("機械鍵盤");

        service.delete(saved.getId());
        assertThat(service.findAll()).isEmpty();
    }

    /**
     * Web 層：列表頁使用 productList，並把商品放進 Model。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void listPageUsesProductListView() throws Exception {
        service.create(product("滑鼠", 690));

        mockMvc.perform(get("/products"))
                .andExpect(view().name("productList"))
                .andExpect(model().attributeExists("products"));
    }

    /**
     * Web 層：送出表單新增商品後導回列表，資料已寫入。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void postCreatesProductAndRedirects() throws Exception {
        mockMvc.perform(post("/products").param("name", "螢幕").param("price", "5990"))
                .andExpect(redirectedUrl("/products"));

        assertThat(service.findAll()).extracting(Product::getName).containsExactly("螢幕");
    }
}
