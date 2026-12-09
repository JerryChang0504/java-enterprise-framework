package com.juitlearn.example.googlelogin.config;

import javax.sql.DataSource;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;

/**
 * 應用關閉時刪除本範例建立的資料表。
 *
 * <p>啟動時由 {@code spring.sql.init} 執行 schema.sql／data.sql 建表與載入初始資料；
 * 這個元件對應地在容器銷毀前執行 {@code sql/mysql/drop.sql}，讓範例「用完即清」。
 * 因為它依賴 {@link DataSource}，Spring 會先銷毀它、最後才關閉連線池，所以關閉時連線仍可用。</p>
 */
@Component
public class DatabaseShutdownCleaner {

    /** 資料來源，用來執行 drop.sql */
    private final DataSource dataSource;

    /**
     * 建構子注入資料來源。
     *
     * @param dataSource Spring Boot 自動設定的資料來源
     */
    public DatabaseShutdownCleaner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 容器銷毀前執行 drop.sql，刪除 login_log 與 app_user 資料表。
     */
    @PreDestroy
    public void dropTables() {
        ResourceDatabasePopulator populator =
                new ResourceDatabasePopulator(new ClassPathResource("sql/mysql/drop.sql"));
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
        System.out.println("  >>> 應用關閉：已刪除資料表 login_log、app_user");
    }
}
