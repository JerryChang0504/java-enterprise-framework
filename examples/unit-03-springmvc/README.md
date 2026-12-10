# Unit 03 - SpringMVC 介紹

## 這個範例示範什麼

傳統 Spring MVC 的請求處理方式：Controller 方法回傳一個「view 名稱」字串，
由 Spring 的 ViewResolver 找到對應樣板（這裡用 **JSP + JSTL**，傳統 Java Web
開發最常見的視圖技術）渲染成網頁回應，跟 Unit 02 的 `@RestController` 直接
回傳資料的風格不同。Unit 05 則會示範較現代的 Thymeleaf 樣板引擎，兩者可以
互相對照。

本資料夾下的 `exp-login-lab/` 子資料夾是延伸的登入功能練習，是獨立的
Maven 專案，請另外開啟、另外執行。

## 專案結構

```
com.juitlearn.example.unit03
├── Unit03Application.java          應用程式進入點（@SpringBootApplication）
├── controller/GreetingController   GET /greeting，回傳 view 名稱（@Controller）
└── config/StartupLinkPrinter       啟動完成後在 terminal 印出入口頁面連結

src/main/webapp
├── WEB-INF/views/greeting.jsp      Controller 回傳的 view（放 WEB-INF 下不能被網址直接存取）
└── css/style.css                   畫面樣式（放 WEB-INF 外，可由網址直接載入）
```

## 怎麼執行

1. 用 VS Code 開啟 `unit-03-springmvc/`
2. 執行 `Unit03Application.java` 或 `mvn spring-boot:run`
   （**注意**：這個專案是 `war` packaging 才能支援 JSP，請務必用
   `mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**打包成
   jar/war 後用 `java -jar` 執行 —— JSP 在可執行 jar/war 裡無法運作，
   這是 Spring Boot 的已知限制）
3. 瀏覽器打開 <http://localhost:8080/greeting?name=Jerry>，會看到渲染後的網頁
   （畫面套用了 `src/main/webapp/css/style.css`，不是單純的瀏覽器預設樣式）

## 測試

```bash
mvn test
```

共 2 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-03-springmvc/README.md](../../docs/unit-03-springmvc/README.md)
