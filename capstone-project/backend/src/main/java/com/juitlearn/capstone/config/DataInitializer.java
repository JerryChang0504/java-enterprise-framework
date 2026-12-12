package com.juitlearn.capstone.config;

import com.juitlearn.capstone.entity.Product;
import com.juitlearn.capstone.entity.Role;
import com.juitlearn.capstone.entity.ShopUser;
import com.juitlearn.capstone.repository.ProductRepository;
import com.juitlearn.capstone.repository.ShopUserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 啟動時建立示範資料；已有資料就跳過，所以重啟不會重複或覆蓋。
 * BCrypt 雜湊每次都不同，無法寫死在 SQL 腳本，所以示範帳號用程式建立。
 * 帳號：admin@demo.com／admin1234（ADMIN）、user@demo.com／user1234（USER），與前端 mock 一致。
 * 商品種子資料只在 product 資料表為空時寫入（H2 profile 的商品由 data.sql 提供，這裡會自動略過）。
 */
@Configuration
public class DataInitializer {

    /**
     * 建立示範會員（Email 不存在才建立）。
     *
     * @param users 會員資料存取
     * @param encoder 密碼雜湊器
     * @return 啟動後執行的初始化工作
     */
    @Bean
    CommandLineRunner seedUsers(ShopUserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByEmail("user@demo.com")) {
                users.save(new ShopUser(null, "user@demo.com", encoder.encode("user1234"), "小明", Role.USER));
            }
            if (!users.existsByEmail("admin@demo.com")) {
                users.save(new ShopUser(null, "admin@demo.com", encoder.encode("admin1234"), "管理員", Role.ADMIN));
            }
        };
    }

    /**
     * 建立示範商品（product 資料表為空才建立）。
     *
     * @param products 商品資料存取
     * @return 啟動後執行的初始化工作
     */
    @Bean
    CommandLineRunner seedProducts(ProductRepository products) {
        return args -> {
            if (products.count() > 0) {
                return;
            }
            products.saveAll(List.of(
                    new Product(null, "手沖咖啡豆 200g", BigDecimal.valueOf(480), 25, true, "淺焙耶加雪菲，花香明亮。"),
                    new Product(null, "陶瓷濾杯組", BigDecimal.valueOf(650), 10, true, "附濾紙 40 張，適合 1~2 人。"),
                    new Product(null, "不鏽鋼保溫杯", BigDecimal.valueOf(890), 3, true, "500ml，保冷 24 小時。"),
                    new Product(null, "帆布托特包", BigDecimal.valueOf(360), 40, true, "厚磅帆布，可機洗。"),
                    new Product(null, "限量聯名筆記本", BigDecimal.valueOf(220), 0, true, "已售完，等待補貨。"),
                    new Product(null, "舊款杯墊（已下架）", BigDecimal.valueOf(90), 15, false, "")));
        };
    }
}
