# legacy-jsp-servlet-crud

**前置參考專案，不是課程單元**——這個專案代表「傳統 J2EE 開發方式」：Servlet + JSP + 手寫 JDBC，**完全不使用 Spring**（本 repo 唯一一個不是 Spring Boot 的範例），目的是當作後面切換到 Spring MVC 的對照基準。

它示範的是跟 [`examples/unit-04-layering-jpa`](../unit-04-layering-jpa) **完全相同的 Product CRUD（id／name／price）**，刻意用同一個資料模型，方便直接並排比較「以前怎麼寫」跟「用 Spring MVC + Spring Data JPA 之後怎麼寫」。

> 這裡用的是現代的 `jakarta.servlet.*` 命名空間（Jakarta EE 9+ / Servlet 6.0），而不是老 J2EE 時代的 `javax.servlet.*`——這本身也是一個教學點：為了跟本 repo 其他範例共用一致的 Tomcat 10.1.x／Jakarta 命名空間，傳統寫法也要先完成這一步搬遷，這通常是企業真的要把老專案「升級」到新 Java 版本時第一個會遇到的事。

## 這個範例示範什麼

- **沒有框架**：沒有 Spring IoC 容器、沒有 DI、沒有自動配置。`ProductServlet` 自己 `new` 一個 `ProductDao`，`web.xml` 用宣告式 XML 把 URL 對應到 Servlet。
- **手寫 JDBC**：`ProductDao` 每個方法都自己開 `Connection`、自己寫 SQL、自己 `try-with-resources` 關閉資源，沒有連線池、沒有 ORM。
- **手動路由與轉發**：`ProductServlet` 的 `doGet`/`doPost` 自己依 `action` 參數判斷要做什麼，自己呼叫 `RequestDispatcher.forward(...)` 轉給 JSP，寫入資料後自己 `sendRedirect` 回列表頁（Post/Redirect/Get）。
- **內嵌 Tomcat 啟動**：為了保持「clone 下來就能跑」，`Main.java` 用程式碼內嵌一個 Tomcat（而不是要求你另外裝、設定一個外部 Tomcat 容器），這部分是這個範例唯一比較「現代」的地方。

## 怎麼執行

這個專案 **不是** Spring Boot 專案，沒有 `mvn spring-boot:run`，用下面兩種方式擇一：

1. **在 VS Code 直接執行**：打開 `src/main/java/com/juitlearn/example/legacy/Main.java`，在 `public static void main` 上方按 `Run`。
2. **用 Maven 指令**：在這個資料夾下執行
   ```bash
   mvn compile exec:java
   ```

啟動後開瀏覽器到：

```
http://localhost:8080/products
```

可以新增、編輯、刪除商品，資料存在 H2 in-memory 資料庫（`sql/h2/schema.sql` + `sql/h2/data.sql` 啟動時會自動建表、灌測試資料）。`sql/mysql/`、`sql/oracle/` 底下是對應 MySQL／Oracle 的 DDL／DML，供需要接真實資料庫時參考，`Main.java` 預設只會執行 H2 的腳本。

## 對應講義

`docs/legacy-jsp-servlet-crud/notes.md`

## 接下來

這個專案就是「以前」。接下來上課會直接拿 [`examples/unit-04-layering-jpa`](../unit-04-layering-jpa) 做同樣的 Product CRUD，但改用 Spring MVC + Spring Data JPA——可以現場對照：少寫了哪些程式碼（連線管理、SQL、路由设定）、哪些事框架自動幫你做掉了。
