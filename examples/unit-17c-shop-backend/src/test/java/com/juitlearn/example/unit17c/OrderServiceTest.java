package com.juitlearn.example.unit17c;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.example.unit17c.dto.OrderRequest;
import com.juitlearn.example.unit17c.entity.Product;
import com.juitlearn.example.unit17c.entity.ShopOrder;
import com.juitlearn.example.unit17c.entity.ShopUser;
import com.juitlearn.example.unit17c.exception.NotFoundException;
import com.juitlearn.example.unit17c.exception.StockNotEnoughException;
import com.juitlearn.example.unit17c.repository.ProductRepository;
import com.juitlearn.example.unit17c.repository.ShopOrderRepository;
import com.juitlearn.example.unit17c.repository.ShopUserRepository;
import com.juitlearn.example.unit17c.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** OrderService 的單元測試：用 Mockito 取代資料庫，只驗證結帳的業務規則。 */
class OrderServiceTest {

    /** 假的商品資料存取。 */
    private ProductRepository products;

    /** 假的訂單資料存取。 */
    private ShopOrderRepository orders;

    /** 受測物件。 */
    private OrderService service;

    /** 每個測試前重建受測物件與假資料。 */
    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        orders = mock(ShopOrderRepository.class);
        ShopUserRepository users = mock(ShopUserRepository.class);
        when(users.getReferenceById(1L)).thenReturn(new ShopUser());
        when(orders.save(any(ShopOrder.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new OrderService(products, orders, users);
    }

    /**
     * 建立測試用商品。
     *
     * @param id 商品 id
     * @param price 單價
     * @param qty 庫存
     * @param online 是否上架
     * @return 商品
     */
    private Product product(long id, String price, int qty, boolean online) {
        return new Product(id, "商品" + id, new BigDecimal(price), qty, online, "");
    }

    /**
     * 建立只有一個品項的請求。
     *
     * @param productId 商品 id
     * @param qty 數量
     * @return 結帳請求
     */
    private OrderRequest request(long productId, int qty) {
        return new OrderRequest(List.of(new OrderRequest.Line(productId, qty)));
    }

    /** 結帳成功：扣庫存、總額為單價乘數量、明細記下當下單價。 */
    @Test
    void checkoutReducesStockAndComputesTotal() {
        Product p = product(1, "100.00", 5, true);
        when(products.findById(1L)).thenReturn(Optional.of(p));

        var result = service.checkout(1L, request(1, 3));

        assertThat(p.getQuantity()).isEqualTo(2);
        assertThat(result.getTotalAmount()).isEqualByComparingTo("300");
        assertThat(result.getItems().get(0).getUnitPrice()).isEqualByComparingTo("100");
    }

    /** 庫存不足要丟出例外，而且不能儲存訂單。 */
    @Test
    void insufficientStockThrowsAndNothingIsSaved() {
        when(products.findById(1L)).thenReturn(Optional.of(product(1, "100.00", 2, true)));

        assertThatThrownBy(() -> service.checkout(1L, request(1, 3)))
                .isInstanceOf(StockNotEnoughException.class);
        verify(orders, never()).save(any());
    }

    /** 下架商品不能購買。 */
    @Test
    void offlineProductCannotBeBought() {
        when(products.findById(1L)).thenReturn(Optional.of(product(1, "100.00", 9, false)));

        assertThatThrownBy(() -> service.checkout(1L, request(1, 1))).isInstanceOf(NotFoundException.class);
    }

    /** 商品不存在要丟 NotFound。 */
    @Test
    void unknownProductThrowsNotFound() {
        when(products.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.checkout(1L, request(99, 1))).isInstanceOf(NotFoundException.class);
    }
}
