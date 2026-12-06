package com.juitlearn.example.legacyspring.service;

import com.juitlearn.example.legacyspring.dao.ProductDao;
import com.juitlearn.example.legacyspring.model.Product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品的業務邏輯層。
 *
 * <p>legacy-jsp-servlet-crud 沒有這一層——{@code ProductServlet} 直接呼叫
 * {@code ProductDao}。這裡刻意多加一層 {@link ProductService}，示範 Spring
 * 專案常見的「Controller → Service → Dao」三層架構：Controller 只管 HTTP
 * 請求/回應與畫面導向，商業邏輯（目前只是單純轉呼叫，但未來可以加驗證、
 * 交易邊界等）集中在 Service，Dao 只管資料庫存取。</p>
 */
@Service
public class ProductService {

    /** 資料存取層，由 Spring 容器注入。 */
    private final ProductDao productDao;

    /**
     * 建構子注入 {@link ProductDao}。
     *
     * @param productDao 由容器注入的商品 Dao
     */
    @Autowired
    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    /**
     * 取得所有商品。
     *
     * @return 所有商品的清單
     */
    public List<Product> findAll() {
        return productDao.findAll();
    }

    /**
     * 依主鍵取得單一商品。
     *
     * @param id 商品主鍵
     * @return 對應的商品，查無資料時回傳 {@code null}
     */
    public Product findById(Long id) {
        return productDao.findById(id);
    }

    /**
     * 新增一筆商品。
     *
     * @param product 要新增的商品
     */
    public void create(Product product) {
        productDao.insert(product);
    }

    /**
     * 更新一筆商品。
     *
     * @param product 要更新的商品（須含有效的 id）
     */
    public void update(Product product) {
        productDao.update(product);
    }

    /**
     * 刪除一筆商品。
     *
     * @param id 要刪除的商品主鍵
     */
    public void delete(Long id) {
        productDao.deleteById(id);
    }
}
