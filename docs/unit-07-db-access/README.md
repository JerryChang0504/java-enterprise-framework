# 資料庫操作技術

> **課程安排**：unit-07 現為 1 堂（3 小時），課堂以 Spring Data JPA 為主；JdbcTemplate 與 MyBatis 請閱讀本講義，課堂只做概覽。

> 原始講義：https://hackmd.io/HGEZU72eRjSEiq9_h82mCA

## 學習目標

- 理解 Spring Data JPA、JdbcTemplate、MyBatis 三種資料存取方式的差異
- 能依專案特性選擇合適的技術，甚至混合搭配使用

## 課堂重點

- 專案資料多半存在資料庫中，能有效操作資料庫是後端開發的核心能力
- 原生 JDBC 需要手動管理連線、Statement、ResultSet、例外與交易，程式碼繁瑣、忘記關閉資源容易造成連線洩漏、一致性也較差
- Spring 透過更高層的抽象與自動資源管理，減輕這些負擔，讓開發者能專注在商業邏輯與資料模型上
- 三種技術比較：
  - **Spring Data JPA**：以 Entity／Repository 為核心的高階 ORM，開發速度最快，適合單表查詢，但對 SQL 掌控度較低、處理複雜關聯較吃力
  - **JDBC Template**：中階工具，自己寫 SQL、用 RowMapper 做資料映射，SQL 掌控度高、能處理複雜關聯，但開發速度較慢
  - **MyBatis**：SQL 映射框架，SQL 寫在 XML 或註解中，同樣掌控度高、能處理複雜關聯，開發速度也比 JPA 慢
- 選型依據：專案特性、資料模型複雜度、效能需求
- 實務上常混合使用：例如核心 CRUD 用 Spring Data JPA，複雜查詢與報表用 MyBatis

## 同一個查詢，三種寫法對照

需求：依姓名關鍵字查詢客戶。

```java
// ① Spring Data JPA：只宣告方法，SQL 由框架產生（本課堂主要練習）
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContaining(String keyword);
}

// ② JdbcTemplate：自己寫 SQL，自己把每一列轉成物件
List<Customer> list = jdbcTemplate.query(
    "SELECT id, name, phone FROM customer WHERE name LIKE ?",
    (rs, rowNum) -> new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("phone")),
    "%" + keyword + "%");

// ③ MyBatis：SQL 寫在 Mapper，物件對應交給框架
@Select("SELECT * FROM customer WHERE name LIKE CONCAT('%', #{keyword}, '%')")
List<Customer> findByName(@Param("keyword") String keyword);
```

| | Spring Data JPA | JdbcTemplate | MyBatis |
|---|---|---|---|
| 要自己寫 SQL | 不用（複雜查詢才用 `@Query`） | 要 | 要 |
| 程式碼量 | 最少 | 中 | 中 |
| 複雜報表查詢 | 較吃力 | 好處理 | 好處理 |
| 本課堂 | **主要練習** | 看講義與子檔案 | 看講義與子檔案 |

## 補充：JPA 關聯與 cascade（訂單與明細）

一張訂單有很多筆明細：「多」的那一邊（`OrderItem`）用 `@ManyToOne` 持有外鍵，「一」的那一邊（`Order`）用 `@OneToMany(mappedBy = "order")` 反向對應。

```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
private List<OrderItem> items = new ArrayList<>();
```

- **`mappedBy`**：表示外鍵欄位在對方（`OrderItem.order`）那邊，這一邊只是「反向導覽」，不會多一個欄位。
- **`cascade = ALL`**：對訂單做存檔／刪除，會連同明細一起處理。所以結帳只要 `orders.save(order)`，不用逐筆存明細。
- **關聯一定要「兩邊都設」**：把明細加進 `order.getItems()` 之前，要先 `item.setOrder(order)`，否則外鍵是 null。
- **`LAZY` 與 `EAGER`**：`LAZY` 用到才查（要在 Transaction 內，否則 LazyInitializationException）；`EAGER` 一次載入。明細用 EAGER 是為了回傳訂單時不用再開 Transaction，資料量大時要改用 fetch join。
- **外鍵與刪表順序**：建表腳本要先建被參考的表，刪表則相反（先刪明細、再刪訂單）。

## 常見問題

- 子主題（JdbcTemplate、Spring Data JPA、JPA 關聯、MyBatis）請見同資料夾內對應檔案

## 範例對應

- 範例：`examples/unit-07-db-access`（`/customers` 與 JSP 畫面，以 JdbcTemplate 實作 Repository），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 7 週
