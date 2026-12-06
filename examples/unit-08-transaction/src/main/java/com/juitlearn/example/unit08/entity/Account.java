package com.juitlearn.example.unit08.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 帳戶資料存取物件（Entity）。
 * 主鍵直接用帳戶持有人名稱（owner），不另外產生流水號 id。
 * 全欄位都用 {@code @Getter}；只有 {@code balance} 另外加
 * {@code @Setter}，因為 {@code owner} 是主鍵，建立後不應該被改掉——
 * 這是類別層級 {@code @Getter} 搭配欄位層級 {@code @Setter} 的用法示範。
 * Entity 故意不用 {@code @Data}：它一併產生的 equals/hashCode 在 JPA
 * 延遲載入關聯時容易誤判，詳見 docs/unit-03b-lombok 的說明。
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Account {

    /** 帳戶持有人名稱，同時也是主鍵。 */
    @Id
    private String owner;

    /** 帳戶餘額。 */
    @Setter
    private Integer balance;
}
