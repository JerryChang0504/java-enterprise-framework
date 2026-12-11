# 04. 專案分層結構

> 原始講義：https://hackmd.io/J05JN-akQ3iRRix2ugCCeQ

## 學習目標

- 理解 Controller／Service／Repository 三層各自的職責
- 認識 ORM 與 JPA 的角色與差異

## 課堂重點

- 分層架構（Controller／Service／Repository）讓職責分離，程式更易組織、維護與重用
- Controller（表現層）：接收並回應前端請求，做基本輸入檢查，呼叫 Service，回傳畫面或 JSON；不應包含商業邏輯或資料庫存取，只負責流程控制
- Service（商業邏輯層）：專案的核心，處理商業規則、運算與流程，整合資料庫資料、呼叫外部 API、管理交易（如 `@Transactional`）；不應依賴 HttpRequest／HttpSession 等前端概念
- Repository（DAO，資料存取層）：負責所有資料存取（連線與 CRUD），不應包含商業邏輯或前端資料格式化
- ORM（物件關聯對應）：把 Java 物件對應到資料庫表格，讓開發者用物件操作取代手寫 SQL，介於商業邏輯與資料庫之間；相較傳統 JDBC（需手動管理連線、SQL、參數與結果對應，繁瑣且易出錯），Hibernate 是常見的 ORM 框架範例
- JPA（Java Persistence API）：是一套「規範」而非框架本身，定義 Entity、EntityManager、JPQL 等標準概念；Hibernate 則是 JPA 的其中一種實作

## 最小範例：Entity、Repository、Service 串起來

```java
@Entity                                              // 對應資料表 product
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int price;
    // getter／setter（unit-03b 之後用 Lombok 產生）
}

public interface ProductRepository extends JpaRepository<Product, Long> {}   // 不用寫實作，就有 save、findAll、findById、deleteById

@Service
public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }
    public List<Product> list() { return repo.findAll(); }
}
```

```mermaid
flowchart LR
    C["Controller<br/>接請求、回 JSON"] --> S["Service<br/>商業規則"] --> R["Repository<br/>存取資料"] --> DB[("資料庫")]
```

## 第一次接資料庫：啟動時建表與種子資料

以下是 Spring Boot 連資料庫時最常用的幾個設定（寫在 `application.properties`）：

- **啟動時自動執行 SQL**：`spring.sql.init.mode=always` 會在啟動時執行 `schema.sql`（建表）與 `data.sql`（種子資料）；`spring.sql.init.encoding=UTF-8` 可避免中文亂碼。
- **`spring.jpa.hibernate.ddl-auto`**：`validate` 只「檢查 Entity 與資料表是否一致」、不自動建表，避免悄悄改到資料庫；學習時用 `create-drop`（啟動建表、結束刪表）也可以，正式環境不要用。
- **`CommandLineRunner`**：實作這個介面的 Bean 會在應用啟動完成後執行一次，適合建立示範資料（例如密碼要先做雜湊、無法寫死在 SQL 的帳號，unit-08b 會用到）：

```java
@Component
public class DataInitializer implements CommandLineRunner {
    @Override
    public void run(String... args) { /* 啟動後執行一次 */ }
}
```

## 常見問題

- 子主題「資料庫連線 與 Spring Data JPA」請見同資料夾內 `db-connection-and-jpa.md`

## 範例對應

- 範例：`examples/unit-04-layering-jpa`（REST 與 JSP 畫面共用同一個 `ProductService`），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 3、4 週
