package com.juitlearn.example.legacy.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.example.legacy.model.Product;
import com.juitlearn.example.legacy.util.JdbcUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * ProductDao 測試：直接用 H2 記憶體資料庫驗證手寫 JDBC 的 CRUD（不需要啟動 Tomcat）。
 */
class ProductDaoTest {

    /** 被測的資料存取物件。 */
    private final ProductDao dao = new ProductDao();

    /**
     * 每個測試前重建 product 資料表，確保測試之間互不影響。
     *
     * @throws SQLException 建表失敗
     */
    @BeforeEach
    void resetTable() throws SQLException {
        try (Connection conn = JdbcUtil.getConnection(); Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS product");
            st.execute("CREATE TABLE product (id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, price DOUBLE)");
        }
    }

    /**
     * 建立測試用商品。
     *
     * @param name  商品名稱
     * @param price 單價
     * @return 尚未寫入資料庫的商品物件
     */
    private Product product(String name, double price) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        return p;
    }

    /**
     * 新增後可以用 findAll 查到。
     *
     * @throws SQLException 資料庫例外
     */
    @Test
    void insertThenFindAll() throws SQLException {
        dao.insert(product("鍵盤", 1990));
        dao.insert(product("滑鼠", 690));

        assertThat(dao.findAll()).extracting(Product::getName).containsExactly("鍵盤", "滑鼠");
    }

    /**
     * findById 找得到時回傳商品，找不到時回傳 null。
     *
     * @throws SQLException 資料庫例外
     */
    @Test
    void findByIdReturnsNullWhenMissing() throws SQLException {
        dao.insert(product("螢幕", 5990));
        Long id = dao.findAll().get(0).getId();

        assertThat(dao.findById(id).getName()).isEqualTo("螢幕");
        assertThat(dao.findById(-1L)).isNull();
    }

    /**
     * 修改後再查詢會看到新資料。
     *
     * @throws SQLException 資料庫例外
     */
    @Test
    void updateChangesRow() throws SQLException {
        dao.insert(product("舊名", 100));
        Product saved = dao.findAll().get(0);
        saved.setName("新名");
        saved.setPrice(200.0);

        dao.update(saved);

        Product reloaded = dao.findById(saved.getId());
        assertThat(reloaded.getName()).isEqualTo("新名");
        assertThat(reloaded.getPrice()).isEqualTo(200.0);
    }

    /**
     * 刪除後查不到。
     *
     * @throws SQLException 資料庫例外
     */
    @Test
    void deleteRemovesRow() throws SQLException {
        dao.insert(product("待刪除", 1));
        Long id = dao.findAll().get(0).getId();

        dao.deleteById(id);

        assertThat(dao.findAll()).isEmpty();
    }
}
