# 03b. 減少樣板程式碼：Lombok

## 學習目標

- 理解為什麼團隊開發常導入 Lombok：讓程式碼聚焦在業務邏輯，而不是重複的
  getter／setter／建構子
- 能在 Spring Boot 3 專案導入 Lombok（Maven 依賴＋IDE 擴充套件）
- 熟悉常用註解：`@Getter`、`@Setter`、`@NoArgsConstructor`、
  `@AllArgsConstructor`、`@RequiredArgsConstructor`、`@ToString`、
  `@EqualsAndHashCode`、`@Data`、`@Builder`、`@Slf4j`
- 知道 JPA Entity 搭配 Lombok 時該避開哪些陷阱

## 課堂重點

- **為什麼需要 Lombok**：一個只有三、四個欄位的 Entity 或 DTO，光是
  getter／setter／建構子就可能寫掉三、四十行，真正的業務邏輯反而被淹沒。
  Lombok 用註解在「編譯期」自動產生這些方法——原始碼看不到，但編譯出來
  的 `.class` 檔跟自己手寫的效果一樣；少了打字的工夫，程式碼也更好讀。
- **安裝與設定**：
  - Maven 依賴：加入 `org.projectlombok:lombok`，`scope` 設為
    `provided`（只在編譯期需要，不會包進最終的執行檔）；`spring-boot-starter-parent`
    已經管理好版本號，不用自己指定。
  - VS Code：安裝 "Lombok Annotations Support for VS Code" 延伸套件，
    讓編輯器看得懂 `@Getter` 這些註解產生出來的方法（不裝的話，IDE 會
    誤以為程式碼呼叫了不存在的方法，跳出一堆紅字錯誤，但其實編譯是
    正常的）。
  - Annotation Processing 原理：Lombok 是一個「編譯期註解處理器」
    （Annotation Processor），在 `javac` 編譯的過程中介入，直接在產生
    bytecode 的階段插入方法，不是跑一個額外的程式碼產生工具、也不會
    留下額外的 `.java` 檔。
- **常用註解逐一說明**：
  - `@Getter` / `@Setter`：放在類別上套用到所有欄位，或放在單一欄位上
    只套用該欄位——例如主鍵欄位通常只給 `@Getter`，不給 `@Setter`，
    藉此表達「建立後不可更動」。
  - `@NoArgsConstructor`：產生無參數建構子；JPA Entity 規定要有無參數
    建構子供框架反射使用，但又不希望外部程式碼亂用，可以寫成
    `@NoArgsConstructor(access = AccessLevel.PROTECTED)`。
  - `@AllArgsConstructor`：產生包含所有欄位的建構子（依欄位宣告順序）。
  - `@RequiredArgsConstructor`：只產生包含 `final` 欄位（或標記
    `@NonNull`）的建構子，常用在建構子注入的 Service／Controller。
  - `@ToString`：產生 `toString()`，預設列出所有欄位；可以用
    `@ToString.Exclude` 排除敏感欄位（例如密碼）。
  - `@EqualsAndHashCode`：產生 `equals()`／`hashCode()`。
  - `@Data`：上面 `@Getter`／`@Setter`／`@ToString`／
    `@EqualsAndHashCode`／`@RequiredArgsConstructor` 的組合包，純 DTO／
    POJO 很適合直接用它一次到位。
  - `@Builder`：產生建構者模式的 `XxxBuilder`，`Xxx.builder().欄位(值)…build()`
    串接寫法，欄位多的時候比一長串建構子參數好讀、好維護。
  - `@Slf4j`：在類別裡自動產生一個 `private static final Logger log`
    欄位，不用自己手動宣告 `LoggerFactory.getLogger(...)`。
- **搭配 JPA Entity 的注意事項**：Entity **不建議**直接套用 `@Data`。
  原因是 `@Data` 包含的 `equals()`／`hashCode()`／`toString()` 都會存取
  到所有欄位，如果其中有 `@ManyToOne`／`@OneToMany` 這類延遲載入
  （lazy loading）的關聯欄位，呼叫 `toString()` 或 `equals()` 可能會
  意外觸發一次沒必要的資料庫查詢，甚至在 Session 已關閉時丟出
  `LazyInitializationException`。較安全的作法是只組合
  `@Getter` + `@Setter` + `@NoArgsConstructor` + `@AllArgsConstructor`，
  需要時再手動寫 `equals()`／`hashCode()`（通常只比對主鍵）。DTO／純
  POJO 沒有這個問題，可以放心用 `@Data`／`@Builder`。

## 常見問題

- 改完註解後 IDE 一堆紅字說「找不到方法」：通常是沒裝 Lombok 的 IDE
  擴充套件，或裝了但專案還沒重新載入／重新索引，跟程式本身能不能編譯
  是兩回事。
- Entity 用了 `@Data` 結果跑出奇怪的無窮遞迴或延遲載入例外：這正是
  上面提到的陷阱，改成 `@Getter` + `@Setter` + 建構子註解的組合即可。

## 練習案例

1. 先看 `examples/unit-03b-lombok` 的 `before`／`after` 兩個版本，
   對照同一個 `Student` 類別手寫版跟 Lombok 版的差異，執行專案裡的
   `CommandLineRunner`／REST 端點，確認兩邊行為一致。
2. 回頭看 `examples/unit-01-spring-intro`～`unit-03-springmvc` 裡任何
   手寫 getter／setter／建構子的小類別，練習改寫成 Lombok 版本。
3. 從 `examples/unit-04-layering-jpa` 開始，後續所有範例的 Entity／DTO
   都已經改用 Lombok 撰寫（`Product`、`Book`、`Member`、`Task`、
   `Customer`、`Account`、`MemberRecord`），可以逐一對照 `docs/unit-03b-lombok`
   這裡教的規則，確認每個類別為什麼選了這組註解。

## 範例對應

- 範例：`examples/unit-03b-lombok`（`before`／`after` 對照），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 3 週
- 備註：從 unit-04 起，所有範例的 Entity／DTO 都用 Lombok 撰寫（Entity 不用 `@Data`）。
