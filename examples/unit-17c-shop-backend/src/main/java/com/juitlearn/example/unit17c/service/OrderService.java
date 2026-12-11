package com.juitlearn.example.unit17c.service;

import com.juitlearn.example.unit17c.dto.OrderRequest;
import com.juitlearn.example.unit17c.dto.OrderResponse;
import com.juitlearn.example.unit17c.entity.OrderItem;
import com.juitlearn.example.unit17c.entity.Product;
import com.juitlearn.example.unit17c.entity.ShopOrder;
import com.juitlearn.example.unit17c.exception.ForbiddenException;
import com.juitlearn.example.unit17c.exception.NotFoundException;
import com.juitlearn.example.unit17c.exception.StockNotEnoughException;
import com.juitlearn.example.unit17c.repository.ProductRepository;
import com.juitlearn.example.unit17c.repository.ShopOrderRepository;
import com.juitlearn.example.unit17c.repository.ShopUserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 結帳與訂單查詢。結帳是單一 Transaction：建單、明細、扣庫存要嘛全成功，要嘛全回滾。 */
@Service
public class OrderService {

    /** 商品資料存取。 */
    private final ProductRepository products;

    /** 訂單資料存取。 */
    private final ShopOrderRepository orders;

    /** 會員資料存取。 */
    private final ShopUserRepository users;

    /**
     * 建立服務。
     *
     * @param products 商品資料存取
     * @param orders 訂單資料存取
     * @param users 會員資料存取
     */
    public OrderService(ProductRepository products, ShopOrderRepository orders, ShopUserRepository users) {
        this.products = products;
        this.orders = orders;
        this.users = users;
    }

    /**
     * 結帳。任何一項庫存不足就丟出 {@link StockNotEnoughException}，
     * 因為整個方法在同一個 Transaction，先前已扣的庫存也會一併回滾。
     *
     * @param userId 下單會員 id（來自 JWT）
     * @param request 購買品項
     * @return 建立好的訂單
     * @throws NotFoundException 商品不存在或已下架時
     * @throws StockNotEnoughException 庫存不足時
     */
    @Transactional
    public OrderResponse checkout(Long userId, OrderRequest request) {
        ShopOrder order = new ShopOrder();
        order.setUser(users.getReferenceById(userId));
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());
        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.Line line : request.getItems()) {
            Product p = products.findById(line.getProductId()).filter(Product::isOnline)
                    .orElseThrow(() -> new NotFoundException("商品 " + line.getProductId() + " 不存在"));
            if (p.getQuantity() < line.getQuantity()) {
                throw new StockNotEnoughException("「" + p.getName() + "」庫存不足（剩 " + p.getQuantity() + "）");
            }
            p.setQuantity(p.getQuantity() - line.getQuantity());
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(p);
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(p.getPrice());
            order.getItems().add(item);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
        }
        order.setTotalAmount(total);
        return OrderResponse.from(orders.save(order));
    }

    /**
     * 查詢自己的訂單，新的在前。
     *
     * @param userId 會員 id
     * @return 訂單清單
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> listMine(Long userId) {
        return orders.findByUserIdOrderByIdDesc(userId).stream().map(OrderResponse::from).toList();
    }

    /**
     * 查詢單筆訂單；只能看自己的。
     *
     * @param userId 會員 id
     * @param orderId 訂單 id
     * @return 訂單
     * @throws NotFoundException 訂單不存在時
     * @throws ForbiddenException 訂單屬於別人時
     */
    @Transactional(readOnly = true)
    public OrderResponse getMine(Long userId, Long orderId) {
        ShopOrder o = orders.findById(orderId).orElseThrow(() -> new NotFoundException("找不到訂單"));
        if (!o.getUser().getId().equals(userId)) {
            throw new ForbiddenException("不能查看別人的訂單");
        }
        return OrderResponse.from(o);
    }
}
