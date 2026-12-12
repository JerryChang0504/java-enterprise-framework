package com.juitlearn.capstone;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.capstone.dto.OrderRequest;
import com.juitlearn.capstone.entity.Product;
import com.juitlearn.capstone.exception.StockNotEnoughException;
import com.juitlearn.capstone.repository.ProductRepository;
import com.juitlearn.capstone.service.OrderService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** 並行結帳測試：庫存只有 1 件，同時有 8 個人搶購，只能有 1 個成功（驗證悲觀鎖防超賣）。 */
@SpringBootTest
@ActiveProfiles("h2")
class OrderConcurrencyTest {

    /** 結帳服務。 */
    @Autowired
    private OrderService orderService;

    /** 商品資料存取。 */
    @Autowired
    private ProductRepository products;

    /**
     * 8 個執行緒同時搶購庫存 1 的商品：恰好 1 個成功，其餘庫存不足，最後庫存為 0（不會變負）。
     *
     * @throws Exception 執行緒錯誤時
     */
    @Test
    void onlyOneBuyerWinsTheLastItem() throws Exception {
        Product p = products.save(new Product(null, "限量搶購品", new BigDecimal("100.00"), 1, true, ""));
        int buyers = 8;
        ExecutorService pool = Executors.newFixedThreadPool(buyers);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            futures.add(pool.submit(() -> {
                try {
                    start.await();
                    orderService.checkout(1L, new OrderRequest(List.of(new OrderRequest.Line(p.getId(), 1))));
                    success.incrementAndGet();
                } catch (StockNotEnoughException e) {
                    soldOut.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();

        assertThat(success.get()).isEqualTo(1);
        assertThat(soldOut.get()).isEqualTo(buyers - 1);
        assertThat(products.findById(p.getId()).orElseThrow().getQuantity()).isZero();
    }
}
