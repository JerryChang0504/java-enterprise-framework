# Unit 06c - 自動化測試

## 這個範例示範什麼

用一個小型會員 API（查詢、搜尋、新增、刪除），示範**四種層級的自動化測試**，並比較它們的差別：

| 層級 | 測試類別 | 啟動範圍 | 速度 | 用來驗證什麼 |
|---|---|---|---|---|
| 單元測試 | `MemberServiceTest` | 不啟動 Spring，Repository 用 Mockito 假造 | 最快 | 業務規則（空關鍵字、Email 重複、查無資料） |
| Controller 切片 | `MemberControllerTest` | 只啟動 Web 層（`@WebMvcTest`），Service 是假的 | 快 | HTTP 狀態碼、JSON、參數驗證 |
| Repository 切片 | `MemberRepositoryTest` | 只啟動 JPA + H2（`@DataJpaTest`） | 快 | 自訂查詢、資料庫限制（唯一索引） |
| 整合測試 | `MemberIntegrationTest` | 啟動完整 Spring 容器（`@SpringBootTest`） | 最慢 | 各層串起來是否正確 |

另外示範：`@ParameterizedTest`（同一個測試跑多組資料）、`ArgumentCaptor`（檢查存進去的內容）、`verify(..., never())`（確認沒有做不該做的事）、`@DisplayName`（中文測試名稱）。

## 先決條件（clone 之後要做什麼）

只需要 JDK 17 與 Maven，**不需要安裝資料庫**（H2 記憶體資料庫），不需要任何設定。

## 專案結構

```text
src/main/java/com/juitlearn/example/unit06c   被測試的程式
├── controller/MemberController      REST API（用 MockMvc 測）
├── service/MemberService            業務規則（用 Mockito 測）
├── repository/MemberRepository      資料存取（用 @DataJpaTest 測）
├── entity/Member、dto/MemberRequest
├── exception/                       例外與統一錯誤格式
└── config/                          DataInitializer、StartupLinkPrinter

src/test/java/com/juitlearn/example/unit06c   測試
├── service/MemberServiceTest
├── controller/MemberControllerTest
├── repository/MemberRepositoryTest
└── MemberIntegrationTest
```

## 怎麼執行

```bash
cd examples/unit-06c-testing
mvn test                 # 跑全部測試
mvn spring-boot:run      # 也可以把應用程式跑起來，開 http://localhost:8080/swagger-ui.html
```

跑單一測試：`mvn test -Dtest=MemberServiceTest`，或 `mvn test -Dtest=MemberServiceTest#createRejectsDuplicateEmail`。

## 建議的閱讀順序

1. 先看 `MemberServiceTest`：最簡單，看 `@Mock`、`when(...).thenReturn(...)`、`verify` 怎麼用。
2. 再看 `MemberControllerTest`：看 MockMvc 怎麼假裝送出請求並檢查 JSON。
3. 再看 `MemberRepositoryTest`：看為什麼自訂查詢也要測。
4. 最後看 `MemberIntegrationTest`：比較它和前三個的差別（啟動時間、能抓到的問題）。
5. 照 `TESTING.md` 做「故意弄壞一行」實驗，觀察哪些層級的測試會變紅。

## 測試

```bash
mvn test
```

共 20 個測試方法（參數化測試展開後 Maven 顯示 23 個）。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-06c-testing/README.md](../../docs/unit-06c-testing/README.md)
