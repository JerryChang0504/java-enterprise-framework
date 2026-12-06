package com.juitlearn.example.legacyspring.dao;

import com.juitlearn.example.legacyspring.model.Product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品資料存取層，用 Spring 的 {@link JdbcTemplate} 存取 product 資料表。
 *
 * <p>對照 legacy-jsp-servlet-crud 的 {@code ProductDao}：那邊每個方法都要自己
 * 寫 {@code try (Connection conn = JdbcUtil.getConnection(); ...)}、自己處理
 * {@code SQLException}、自己把 {@code ResultSet} 轉成 {@link Product}；這裡
 * {@link JdbcTemplate} 把「開連線、關連線、例外轉換」都做掉了，只需要給 SQL
 * 字串、參數，以及一個 {@link RowMapper} 告訴它怎麼把一列資料轉成物件。</p>
 *
 * <p>這個類別本身也是被 Spring 容器管理的 Bean（{@code @Repository} 是
 * {@code @Component} 的語意化版本，順便讓 Spring 把 JDBC 的 {@code SQLException}
 * 轉成 Spring 自己的 {@code DataAccessException} 階層），{@link #jdbcTemplate}
 * 由建構子注入，不用自己 {@code new}。</p>
 */
@Repository
public class ProductDao {

    /** 執行 SQL 的核心元件，由 Spring 容器注入，底層會用 applicationContext.xml 設定的 dataSource。 */
    private final JdbcTemplate jdbcTemplate;

    /** 把一列查詢結果（ResultSet 的一行）轉成 {@link Product} 物件的規則，供所有查詢方法共用。 */
    private static final RowMapper<Product> PRODUCT_ROW_MAPPER = (rs, rowNum) -> {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getDouble("price"));
        return product;
    };

    /**
     * 建構子注入 {@link JdbcTemplate}——Spring 的建構子注入是官方建議的 DI 方式，
     * 比欄位注入（{@code @Autowired} 直接標在欄位上）更容易寫單元測試。
     *
     * @param jdbcTemplate 由容器注入的 JdbcTemplate
     */
    @Autowired
    public ProductDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 查詢所有商品，依 id 排序。
     *
     * @return 所有商品的清單
     */
    public List<Product> findAll() {
        return jdbcTemplate.query("SELECT id, name, price FROM product ORDER BY id", PRODUCT_ROW_MAPPER);
    }

    /**
     * 依主鍵查詢單一商品。
     *
     * @param id 商品主鍵
     * @return 對應的商品，查無資料時回傳 {@code null}
     */
    public Product findById(Long id) {
        List<Product> result = jdbcTemplate.query(
                "SELECT id, name, price FROM product WHERE id = ?", PRODUCT_ROW_MAPPER, id);
        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * 新增一筆商品。
     *
     * @param product 要新增的商品（id 欄位會被忽略，由資料庫自動產生）
     */
    public void insert(Product product) {
        jdbcTemplate.update(
                "INSERT INTO product (name, price) VALUES (?, ?)",
                product.getName(), product.getPrice());
    }

    /**
     * 依主鍵更新一筆商品的名稱與價格。
     *
     * @param product 要更新的商品（須含有效的 id）
     */
    public void update(Product product) {
        jdbcTemplate.update(
                "UPDATE product SET name = ?, price = ? WHERE id = ?",
                product.getName(), product.getPrice(), product.getId());
    }

    /**
     * 依主鍵刪除一筆商品。
     *
     * @param id 要刪除的商品主鍵
     */
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM product WHERE id = ?", id);
    }
}
