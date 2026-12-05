# Unit 03 - SpringMVC 介紹

## 這個範例示範什麼

傳統 Spring MVC 的請求處理方式：Controller 方法回傳一個「view 名稱」字串，
由 Spring 的 ViewResolver 找到對應樣板（這裡用 Thymeleaf）渲染成網頁回應，
跟 Unit 02 的 `@RestController` 直接回傳資料的風格不同。

本資料夾下的 `exp-login-lab/` 子資料夾是延伸的登入功能練習，是獨立的
Maven 專案，請另外開啟、另外執行。

## 怎麼執行

1. 用 VS Code 開啟 `unit-03-springmvc/`
2. 執行 `Unit03Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/greeting?name=Jerry>，會看到渲染後的網頁

## 對應講義

[docs/unit-03-springmvc/notes.md](../../docs/unit-03-springmvc/notes.md)
