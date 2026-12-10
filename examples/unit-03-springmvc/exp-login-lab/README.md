# 範例：exp-login-lab

> 原始講義：https://hackmd.io/55dkut16QE6cqAbymyNU4g

## 這個範例示範什麼

一個最小化、原創重寫的登入／登出流程：JSP 登入表單 → Controller 用
`LoginService`（示範用的寫死帳密判斷）驗證 → 驗證成功把使用者名稱放進
`HttpSession` 並導向歡迎頁，驗證失敗則顯示錯誤訊息並留在登入頁；歡迎頁
提供登出連結清除 Session。對應講義裡原本還有註冊、大頭貼上傳、連線真實
MySQL 等內容，這裡先聚焦在登入／登出這條最核心的流程，其餘延伸功能可以
當作練習自己加上去。視圖技術採用傳統 JSP + JSTL，跟上層 `unit-03-springmvc/`
一致。

## 專案結構

```
com.juitlearn.example.explogin
├── ExpLoginLabApplication.java     應用程式進入點（@SpringBootApplication）
├── controller/LoginController      登入／歡迎／登出頁面的請求處理（@Controller）
├── service/LoginService            帳號密碼驗證邏輯（@Service）
└── config/StartupLinkPrinter       啟動完成後在 terminal 印出入口頁面連結

src/main/webapp
├── WEB-INF/views/login.jsp         登入畫面
├── WEB-INF/views/welcome.jsp       登入成功後的歡迎畫面
└── css/style.css                   畫面樣式
```

## 怎麼執行

1. 用 VS Code 開啟 `unit-03-springmvc/exp-login-lab/`（跟上層 `unit-03-springmvc/`
   是兩個獨立專案，分開開啟）
2. 執行 `ExpLoginLabApplication.java` 或 `mvn spring-boot:run`
   （**注意**：此專案為 `war` packaging 才能支援 JSP，請用
   `mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**用
   `java -jar` 執行打包後的 jar/war —— JSP 在可執行 jar/war 中無法運作）
3. 瀏覽器打開 <http://localhost:8080/>，用帳號 `aaa` / 密碼 `111` 登入，
   登入成功會導到歡迎頁，可以點登出回到登入頁
   （畫面套用了 `src/main/webapp/css/style.css`，置中卡片式登入表單，不是單純的瀏覽器預設樣式）

## 測試

```bash
mvn test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-03-springmvc/README.md](../../../docs/unit-03-springmvc/README.md)
