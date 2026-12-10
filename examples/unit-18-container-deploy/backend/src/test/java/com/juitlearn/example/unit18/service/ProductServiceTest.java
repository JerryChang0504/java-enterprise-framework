package com.juitlearn.example.unit18.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.example.unit18.dto.PageResponse;
import com.juitlearn.example.unit18.dto.ProductRequest;
import com.juitlearn.example.unit18.dto.ProductResponse;
import com.juitlearn.example.unit18.entity.Product;
import com.juitlearn.example.unit18.exception.ProductNotFoundException;
import com.juitlearn.example.unit18.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * ProductService 單元測試（Mockito，不啟動 Spring、不連資料庫）。
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    /** 假的 Repository。 */
    @Mock
    private ProductRepository repository;

    /** 被測物件，Mockito 自動把假 Repository 注入。 */
    @InjectMocks
    private ProductService service;

    /**
     * 建立測試用商品。
     *
     * @param id 商品主鍵
     * @return 商品
     */
    private Product sample(Long id) {
        return new Product(id, "無線滑鼠", "靜音", new BigDecimal("399.00"), 60, true);
    }

    /** 查無商品時應拋出 ProductNotFoundException。 */
    @Test
    @DisplayName("findById：查無商品拋出 ProductNotFoundException")
    void findByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    /** 找得到商品時回傳對應內容。 */
    @Test
    @DisplayName("findById：找得到時回傳商品")
    void findByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample(1L)));

        ProductResponse response = service.findById(1L);

        assertThat(response.getName()).isEqualTo("無線滑鼠");
        assertThat(response.getPrice()).isEqualByComparingTo("399.00");
    }

    /** 每頁筆數超過上限時要被限制，頁碼為負數時視為 0。 */
    @Test
    @DisplayName("list：size 超過上限、page 為負數時會被修正（邊界情況）")
    void listClampsPageAndSize() {
        Page<Product> empty = new PageImpl<>(List.of(), PageRequest.of(0, 50), 0);
        when(repository.findByOnlineTrueAndNameContainingIgnoreCase(any(), any())).thenReturn(empty);

        service.list(null, -5, 9999);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findByOnlineTrueAndNameContainingIgnoreCase(eq(""), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(ProductService.MAX_PAGE_SIZE);
    }

    /** 列表會把 Entity 轉成 DTO 並帶出總筆數。 */
    @Test
    @DisplayName("list：回傳分頁資訊")
    void listReturnsPage() {
        Page<Product> page = new PageImpl<>(List.of(sample(1L)), PageRequest.of(0, 10), 1);
        when(repository.findByOnlineTrueAndNameContainingIgnoreCase(any(), any())).thenReturn(page);

        PageResponse<ProductResponse> result = service.list("滑鼠", 0, 10);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    /** 新增商品時預設為上架。 */
    @Test
    @DisplayName("create：新增的商品預設上架")
    void createIsOnline() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(7L);
            return p;
        });
        ProductRequest request = new ProductRequest();
        request.setName("新商品");
        request.setPrice(new BigDecimal("10.00"));
        request.setQuantity(3);

        ProductResponse response = service.create(request);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().isOnline()).isTrue();
        assertThat(response.getId()).isEqualTo(7L);
    }
}
