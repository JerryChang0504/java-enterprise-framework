# 06c. 自動化測試：JUnit 5、Mockito、MockMvc

> 本單元共 2 堂（6 小時），放在 unit-06b 之後，用 REST 範例來教。
> 範例：[`examples/unit-06c-testing`](../../examples/unit-06c-testing/README.md)（四種層級的測試對照，含 `TESTING.md`）。本課程其他範例也都附有測試，可對照閱讀。

## 學習目標

- 說得出「為什麼要寫自動化測試」，以及單元測試、切片測試、整合測試的差別
- 會用 JUnit 5 寫測試，用 Mockito 假造相依物件
- 會用 MockMvc 測 Controller（狀態碼與 JSON）、用 `@DataJpaTest` 測 Repository
- 知道「測試全綠」不代表「測試有用」，會用「故意弄壞一行程式」驗證測試

## 先備知識

- 已完成 unit-06（REST API）與 unit-06b（Swagger）
- 會執行 `mvn test`（第一次請先看任一範例的 `TESTING.md`）

## 本單元怎麼進行

```mermaid
flowchart LR
    A["為什麼要測試<br/>測試金字塔"] --> B["JUnit 5 基礎"]
    B --> C["Mockito 假物件"]
    C --> D["練習：MemberService 單元測試"]
    D --> E["MockMvc 測 Controller"]
    E --> F["@DataJpaTest 測 Repository"]
    F --> G["何時用 @SpringBootTest"]
    G --> H["邊界情況與回滾"]
```

## 第 1 堂：單元測試

### 1. 為什麼要測試（約 15 分鐘）

手動測試每改一次程式就要重點一遍畫面，越到專案後期越花時間，也越容易漏。自動化測試把「怎麼確認它是對的」寫成程式，改完按一次 `mvn test` 就知道有沒有弄壞別的地方。

```mermaid
flowchart TD
    subgraph 測試金字塔
    U["單元測試：多、快、便宜<br/>只測一個類別，相依物件用假的"]
    S["切片測試：中等<br/>只啟動一層（例如 Web 層）"]
    I["整合測試：少、慢、貴<br/>啟動完整 Spring 容器"]
    end
    U --> S --> I
```

### 2. JUnit 5 基礎（約 30 分鐘）

| 語法 | 用途 |
|---|---|
| `@Test` | 標記這個方法是一個測試 |
| `assertThat(實際值).isEqualTo(預期值)` | 斷言（本課程範例使用 AssertJ，讀起來像英文） |
| `@BeforeEach` | 每個測試開始前先跑，用來準備資料 |
| `@ParameterizedTest` | 同一個測試用多組資料重複跑 |
| `@DisplayName("中文說明")` | 讓測試報告顯示好懂的名稱 |

測試方法的寫法固定三段：**準備（Arrange）→ 執行（Act）→ 驗證（Assert）**。可以看 `examples/unit-01-spring-intro` 的 `GreetingFormatterTest`，這是最短的一個。

### 3. Mockito：假造相依物件（約 40 分鐘）

`MemberService` 需要 `MemberRepository` 才能運作。單元測試只想驗證 Service 的邏輯，不想連資料庫，所以用假的 Repository：

| 語法 | 用途 |
|---|---|
| `@Mock` | 建立假物件 |
| `@InjectMocks` | 把假物件放進要測的類別 |
| `when(...).thenReturn(...)` | 規定假物件被呼叫時回傳什麼 |
| `verify(...)` | 確認假物件真的被呼叫過（或沒被呼叫） |

範例：`examples/supplementary-google-oauth2-login` 的 `AppUserServiceTest`，只用 Mockito，不需要資料庫。

### 4. 課堂練習（約 60 分鐘）

替 `MemberService` 寫單元測試，至少包含「查無資料拋出例外」。完成後依 `TESTING.md` 第 4 節做「故意弄壞一行」實驗，確認測試會變紅。

## 第 2 堂：切片測試與整合測試

### 1. `@WebMvcTest` + MockMvc 測 Controller（約 50 分鐘）

只啟動 Web 層，用 MockMvc 假裝送出 HTTP 請求，驗證狀態碼與 JSON。Service 用 `@MockitoBean` 假造（Spring Boot 3.4 起 `@MockBean` 已標示過時，官方改用 `@MockitoBean`，用法相同）。

參考：`examples/unit-02-springboot-intro` 的 `HelloControllerTest`（最簡單）、`examples/unit-06-restful-api` 的 `MemberApiTest`（完整走過新增、查詢、修改、刪除與錯誤格式）。

> JSP 畫面無法由 MockMvc 渲染，所以 JSP 範例的測試驗證的是「導向哪個 view」與「model 裡有什麼資料」；Thymeleaf 範例則可以直接驗證 HTML 內容。

### 2. `@DataJpaTest` 測 Repository（約 30 分鐘）

只啟動 JPA 與 H2 記憶體資料庫，驗證自訂查詢是否正確。參考 `examples/unit-18-container-deploy/backend` 的 `ProductRepositoryTest`。

### 3. `@SpringBootTest` 何時用（約 15 分鐘）

啟動完整容器，最接近真實執行，但最慢。只在需要驗證「各層串起來」時才用，例如 Transaction 回滾。

| 測試種類 | 註解 | 啟動範圍 | 速度 |
|---|---|---|---|
| 單元測試 | `@ExtendWith(MockitoExtension.class)` | 只有被測類別 | 最快 |
| Controller 切片 | `@WebMvcTest` | Web 層 | 快 |
| Repository 切片 | `@DataJpaTest` | JPA + H2 | 快 |
| 整合測試 | `@SpringBootTest` | 全部 | 慢 |

### 4. 邊界情況（約 40 分鐘）

邊界情況就是「正常流程以外」的輸入。先學會三種最常見的：

| 情況 | 測什麼 | 範例斷言 |
|---|---|---|
| 空值／空字串 | 輸入驗證有沒有擋住 | 回 400，或拋 `IllegalArgumentException` |
| 重複資料 | 例如重複註冊同一個 Email | 回 409，且資料庫只有一筆 |
| 查無資料 | 查一個不存在的 id | 回 404，而不是 200 加空內容 |

> **交易回滾**要等學到 unit-08（Transaction）才有意義，屆時再看 `examples/unit-08-transaction` 的 `TransferServiceTest.simulatedFailureRollsBackEverything`：它證明 `@Transactional` 真的有回滾，拿掉註解測試就會變紅。這一週先不要求。

### 5. 前端測試簡介

React 的測試（Vitest + React Testing Library）放在 [unit-17 的「前端測試入門」](../unit-17-react-api-integration/README.md)，約 1.5 小時。每個 React 範例都已附 `npm test`，例如 `examples/unit-17-react-api-integration` 的 `api-integration.test.jsx`。

## 補充：測試「錯誤處理」與 log、用 H2 取代 MySQL

- **整合測試用 H2、正式用 MySQL**：測試類別加 `@ActiveProfiles("h2")`，不需要安裝資料庫就能跑完整的 `@SpringBootTest`。代價是 H2 與 MySQL 語法仍有細微差異，所以 CI 另外會用真的 MySQL 啟動一次。
- **測試專用的 Controller**：在 `src/test/java` 放一個只給測試用的 `@RestController`，故意丟出例外，驗證「非預期錯誤 → 500＋追蹤碼、且不洩漏內部訊息」。這種「故意製造失敗」的測試就是在驗證錯誤處理本身。
- **用 `OutputCaptureExtension` 驗證 log**：測試方法加上 `CapturedOutput output` 參數，就能斷言 log 裡有 `ERROR`、例外類別與追蹤碼：`assertThat(output.getAll()).contains("[" + traceId + "]")`。
- **測試彼此獨立**：整合測試共用同一個資料庫，要讓各測試使用不同的資料（例如不同 Email），或在測試前重建資料，避免「單獨跑會過、全部一起跑會失敗」。

## 常見問題

| 問題 | 回答 |
|---|---|
| 測試全綠就代表沒有 bug 嗎？ | 不是。測試只證明「你想到的情況」沒問題。所以要用故意弄壞程式來確認測試真的會抓到錯。 |
| 要不要每個類別都測？ | 先測有邏輯的地方（Service、驗證、計算），單純的 getter/setter 不用。 |
| 測試要連資料庫嗎？ | 單元測試不要，用 Mockito；Repository 測試用 H2 記憶體資料庫，不需要另外安裝。 |

## 延伸練習

見 `exercises/README.md` 第 6、7 週。

## 對應範例與延伸

- 本課程每個範例的 `TESTING.md`（總表：[所有範例的測試總覽](../../examples/README.md#所有範例的測試總覽)）
- 下一個單元：[unit-07 資料庫操作技術](../unit-07-db-access/README.md)
