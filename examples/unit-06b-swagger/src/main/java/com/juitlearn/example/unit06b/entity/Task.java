package com.juitlearn.example.unit06b.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 純粹放在記憶體裡的待辦事項，不接資料庫——本單元的重點是 Swagger／OpenAPI
 * 文件化的機制本身，刻意不混入 JPA／DB 的複雜度。純 POJO（非 JPA Entity），
 * 沒有延遲載入關聯的顧慮，放心用 {@code @Data} 一次產生 getter／setter／
 * equals／hashCode／toString。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    /** 待辦事項流水號，由 {@link com.juitlearn.example.unit06b.store.TaskStore} 產生。 */
    private Long id;

    /** 待辦事項標題。 */
    private String title;

    /** 是否已完成。 */
    private boolean done;
}
