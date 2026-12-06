package com.juitlearn.example.unit03b.after;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 「Lombok 版」學生資料，跟
 * {@link com.juitlearn.example.unit03b.before.Student} 欄位完全相同，
 * 但 getter／setter／建構子／toString／equals／hashCode 全部交給
 * {@code @Data} 自動產生，額外加 {@code @Builder} 示範建構者模式寫法。
 * 純 DTO／POJO（非 JPA Entity），沒有延遲載入關聯的顧慮，適合直接用
 * {@code @Data}；如果這是 JPA Entity，應該改用
 * {@code @Getter}+{@code @Setter}+建構子註解的組合，詳見
 * docs/unit-03b-lombok 的說明。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    /** 學號。 */
    private Long id;

    /** 姓名。 */
    private String name;

    /** 就讀科系。 */
    private String major;
}
