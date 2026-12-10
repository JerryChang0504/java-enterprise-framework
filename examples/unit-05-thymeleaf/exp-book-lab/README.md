# 範例：exp-book-lab

## 這個範例示範什麼

書籍管理 CRUD 的簡化重寫版：列表（含關鍵字搜尋）、新增、刪除、部分
更新（`update` 方法只覆寫有填值的欄位）。為了讓專案能直接 clone 下來
用 H2 記憶體資料庫執行，這版拿掉了原講義中的登入驗證、圖片上傳、
MySQL 連線與分頁，只保留 Controller → Service → Repository 分層與
CRUD 核心邏輯，方便對照講義學習。

> 原始講義：https://hackmd.io/2gpVVQFhQXStnnc8mtLNlw
> （原講義標題誤植為「exp-login-lab」，內容其實是書籍管理 CRUD）

## 專案結構

```
com.juitlearn.example.expbook
├── ExpBookLabApplication.java        應用程式進入點（@SpringBootApplication）
├── controller/BookController         /books 列表與新增／修改／刪除（@Controller）
├── service/BookService               業務邏輯（@Service）
├── repository/BookRepository         資料存取，繼承 JpaRepository
├── entity/Book                       對應 book 資料表的 JPA Entity
└── config/StartupLinkPrinter         啟動完成後在 terminal 印出入口頁面連結

src/main/resources
├── application.properties            預設設定（H2）；另有 application-mysql／oracle.properties
├── sql/{h2,mysql,oracle}/            三種資料庫的 schema.sql／data.sql
└── templates/books.html              Thymeleaf 樣板
```

依賴方向：`controller` → `service` → `repository` → `entity`。

## 怎麼執行

1. 用 VS Code 開啟 `unit-05-thymeleaf/exp-book-lab/`（跟同層的
   `unit-05-thymeleaf` 主專案是各自獨立的專案，請分開開啟）
2. 執行 `ExpBookLabApplication.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/books>

## 切換資料庫

預設直接用 H2 記憶體資料庫執行，不需要另外安裝，Hibernate 會依
`Book` entity 自動建表（等同 `src/main/resources/sql/h2/schema.sql`，
測試資料在 `sql/h2/data.sql`，皆為參考用腳本，預設不會自動載入）。

若要改接 MySQL 或 Oracle：

1. 依 `docs/appendix/mysql-install` 或 `docs/appendix/oracle-install` 把資料庫裝好
2. 分別用 `src/main/resources/sql/mysql/` 或 `sql/oracle/` 下的
   `schema.sql`、`data.sql` 建表、灌測試資料
3. 視自己的帳密調整 `application-mysql.properties` / `application-oracle.properties`
4. 用對應 profile 啟動：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   # 或
   mvn spring-boot:run -Dspring-boot.run.profiles=oracle
   ```
   這兩個 profile 會自動用 `sql/mysql/` 或 `sql/oracle/` 下的腳本建表、灌資料。

## 測試

```bash
mvn test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-05-thymeleaf/README.md](../../../docs/unit-05-thymeleaf/README.md)
