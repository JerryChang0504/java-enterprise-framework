# Unit 02 - SpringBoot 介紹

## 這個範例示範什麼

第一個 Spring Boot Web 專案：不用另外安裝 Tomcat，`spring-boot-starter-web`
會內嵌一個 Web 伺服器，啟動後就能直接用瀏覽器打一支 REST API。

## 怎麼執行

1. 用 VS Code 開啟 `unit-02-springboot-intro/`
2. 執行 `Unit02Application.java`（Run 按鈕）或在終端機跑：
   ```bash
   mvn spring-boot:run
   ```
3. 瀏覽器打開 <http://localhost:8080/hello>，應該會看到招呼文字；
   也可以帶參數試試 <http://localhost:8080/hello?name=Jerry>

## 對應講義

[docs/unit-02-springboot-intro/README.md](../../docs/unit-02-springboot-intro/README.md)
