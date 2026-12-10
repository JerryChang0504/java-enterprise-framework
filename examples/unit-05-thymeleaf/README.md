# Unit 05 - Thymeleaf 樣板引擎

## 這個範例示範什麼

延續 Unit 03 的基礎，示範 Thymeleaf 常用的迴圈（`th:each`）與條件
（`th:if` / `th:unless`）語法，用一個簡單的購物清單頁面呈現。

子資料夾 `exp-book-lab/` 是另一個**獨立**的完整練習專案（書籍管理
CRUD），不是本專案的一部分，請分開開啟執行。

## 專案結構

```
com.juitlearn.example.unit05
├── Unit05Application.java          應用程式進入點（@SpringBootApplication）
├── controller/ItemsController      GET /items，把清單放進 Model（@Controller）
├── service/ItemService             提供品項清單（資料寫死，不連資料庫）
└── config/StartupLinkPrinter       啟動完成後在 terminal 印出入口頁面連結

src/main/resources/templates/items.html   Thymeleaf 樣板（th:each／th:if／th:unless）
```

## 怎麼執行

1. 用 VS Code 開啟 `unit-05-thymeleaf/`
2. 執行 `Unit05Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/items>

## 測試

```bash
mvn test
```

共 2 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-05-thymeleaf/README.md](../../docs/unit-05-thymeleaf/README.md)
