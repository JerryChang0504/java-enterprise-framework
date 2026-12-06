package com.juitlearn.example.legacy.dao;

import com.juitlearn.example.legacy.model.Product;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品的資料存取物件（DAO）：直接用 JDBC {@link PreparedStatement} 對 H2 資料庫
 * 下 SQL，沒有 Spring Data JPA、沒有 ORM、也沒有連線池——每次呼叫都自己開一個
 * {@link Connection}、用完就關閉。這是刻意寫成最簡單的樣子，單純是為了讓學員
 * 對照「以前都要自己做這些事」，不是正式專案該有的寫法（正式專案至少要用
 * 連線池，例如 HikariCP）。
 */
public class ProductDao {

    /** H2 in-memory 資料庫連線字串；DB_CLOSE_DELAY=-1 讓資料庫在 JVM 存活期間都不會被關閉。 */
    private static final String JDBC_URL = "jdbc:h2:mem:legacydb;DB_CLOSE_DELAY=-1";

    /** H2 預設帳號。 */
    private static final String JDBC_USER = "sa";

    /** H2 預設密碼（空字串）。 */
    private static final String JDBC_PASSWORD = "";

    /**
     * 開啟一個新的資料庫連線。
     *
     * @return 新建立的 JDBC 連線，使用完畢須由呼叫端自行關閉（配合 try-with-resources）
     * @throws SQLException 連線失敗時拋出
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    /**
     * 查詢所有商品，依 id 排序。
     *
     * @return 商品清單；沒有資料時回傳空清單
     * @throws SQLException 查詢失敗時拋出
     */
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT id, name, price FROM product ORDER BY id";
        List<Product> result = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /**
     * 依主鍵查詢單一商品。
     *
     * @param id 商品主鍵
     * @return 符合的商品；查無資料回傳 {@code null}
     * @throws SQLException 查詢失敗時拋出
     */
    public Product findById(Long id) throws SQLException {
        String sql = "SELECT id, name, price FROM product WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 新增一筆商品；{@code product} 的 id 欄位會被忽略，主鍵由資料庫自動產生。
     *
     * @param product 要新增的商品內容
     * @throws SQLException 新增失敗時拋出
     */
    public void insert(Product product) throws SQLException {
        String sql = "INSERT INTO product (name, price) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.executeUpdate();
        }
    }

    /**
     * 依 id 更新一筆既有商品的名稱與價格。
     *
     * @param product 要更新的商品內容（依 {@code product.getId()} 比對要更新哪一筆）
     * @throws SQLException 更新失敗時拋出
     */
    public void update(Product product) throws SQLException {
        String sql = "UPDATE product SET name = ?, price = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setLong(3, product.getId());
            ps.executeUpdate();
        }
    }

    /**
     * 刪除指定主鍵的商品。
     *
     * @param id 要刪除的商品主鍵
     * @throws SQLException 刪除失敗時拋出
     */
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * 把目前游標指到的一列資料轉成 {@link Product} 物件。
     *
     * @param rs 查詢結果的游標，呼叫前必須已經 {@code rs.next()} 指到有效的一列
     * @return 轉換後的商品物件
     * @throws SQLException 讀取欄位失敗時拋出
     */
    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getDouble("price"));
        return product;
    }
}
