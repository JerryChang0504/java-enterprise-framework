# application.yml 與 application.properties 對照

## 學習目標

- 看懂 Spring Boot 兩種設定檔格式（YAML／Properties）彼此的對應寫法
- 知道兩個檔案同時存在時，Spring Boot 實際上以哪一份為準
- 知道往後維護設定時該注意什麼，避免兩份檔案長期不同步

## 為什麼這個課程兩種格式都提供

業界專案兩種格式都還在用：較舊的專案、偏好「扁平、一行一設定」風格的團隊常用 `.properties`；需要巢狀結構、陣列、較不易打錯字的team常用 `.yml`。這個課程從 `unit-01` 開始的每個 Spring Boot 範例，都同時附上 `application.yml` 與 `application.properties`（含對應的 `application-mysql.properties`／`application-oracle.properties` 等 profile 檔），讓學員兩種語法都看得懂、換工作或接手舊專案時不會因為格式不熟而卡關。

## 語法對照表

| 情境 | YAML 寫法 | Properties 寫法 |
|---|---|---|
| 巢狀結構 | `spring:`<br>`  datasource:`<br>`    url: jdbc:h2:mem:db` | `spring.datasource.url=jdbc:h2:mem:db` |
| 多層巢狀 | `spring:`<br>`  jpa:`<br>`    hibernate:`<br>`      ddl-auto: update` | `spring.jpa.hibernate.ddl-auto=update` |
| 列表／陣列 | `my:`<br>`  list:`<br>`    - a`<br>`    - b` | `my.list[0]=a`<br>`my.list[1]=b` |
| 布林值 | `spring.jpa.show-sql: true` | `spring.jpa.show-sql=true` |
| 數字 | `server.port: 8080` | `server.port=8080` |
| 字串（含特殊字元） | `password: "p@ss:word"`（含 `:` 等特殊字元時建議加引號） | `password=p@ss:word`（不需要引號，但 `=`、`:`、空白等字元需要用 `\` 跳脫） |
| 空值 | `password:`（冒號後留白＝空字串） | `password=`（等號後留白＝空字串） |
| 同一層多個 key | 用縮排表示同一個父節點下的兄弟欄位 | 每個 key 都要把完整路徑重複寫一次（沒有縮排可省） |
| 註解 | `# 這是註解` | `# 這是註解` 或 `! 這是註解` |

對照本課程實際的例子（`unit-04-layering-jpa`）：

**`application.yml`**
```yaml
spring:
  application:
    name: unit-04-layering-jpa
  datasource:
    url: jdbc:h2:mem:unit04db
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
server:
  port: 8080
```

**`application.properties`**
```properties
spring.application.name=unit-04-layering-jpa
spring.datasource.url=jdbc:h2:mem:unit04db
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8080
```

兩份檔案代表完全相同的設定值；差別只在格式，不在意義。

## 課堂重點：兩個檔案同時存在時，Spring Boot 以哪一份為準

這是本單元最關鍵的觀念，很多人會誤以為「兩個都會生效、設定值會合併」，但官方文件明講：

> 「It is recommended to stick with one format for your entire application. If you have configuration files with both `.properties` and YAML format in the same location, `.properties` takes precedence.」
> （[Spring Boot 官方文件：Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)）

白話來說：**同一個資料夾下，如果 `application.properties` 跟 `application.yml` 都有同一個 key，`.properties` 裡的值會蓋過 `.yml` 裡的值**。所以本課程每個範例補上 `application.properties` 之後：

- **實際生效、真正啟動時讀到的設定，是 `.properties` 檔**
- `.yml` 檔並沒有被忽略不讀——如果 `.yml` 裡有某個 key 是 `.properties` 沒寫的，那個 key 還是會從 `.yml` 生效；只是「兩邊都有寫」的 key，一律以 `.properties` 為準
- 因此 `.yml` 檔在本課程裡被保留下來，角色是「格式教學對照範本」，不是啟動時的主要設定來源

## 維護注意事項

因為兩份檔案各自獨立維護，**沒有單一事實來源（single source of truth）**：之後如果要改設定（例如換一個 port、調整某個 datasource 參數），兩邊都要改，不然兩個檔案會漸漸不同步——而且因為 `.properties` 才是實際生效的那份，如果只改了 `.yml` 沒改 `.properties`，看起來改了設定、實際上完全沒生效，很容易誤導除錯方向。

建議的作法：

- **以 `.properties` 為準去改**：先改 `.properties`（它是真正生效的檔案），確認行為符合預期後，再回頭把同樣的改動同步進 `.yml`，讓它維持「對照教材」的正確性
- 如果某次調整只是暫時測試用、不想維護兩份，至少在 commit 訊息或程式碼註解裡註明「這次只改了 `.properties`，`.yml` 尚未同步」，避免下一個維護的人誤判
- 正式專案（不是教學範例）裡，更穩妥的做法是整個專案只選一種格式，不要兩種並存——本課程刻意兩種並存純粹是為了教學對照

## 本課程涵蓋範圍

從 `unit-01-spring-intro` 到 `unit-10-spring-batch`（含 `exp-login-lab`、`exp-book-lab`、`unit-03b-lombok`、`unit-06b-swagger`，以及各專案的 `mysql`／`oracle` profile 檔）都已經補上對應的 `.properties` 版本，詳見各範例自己的 `src/main/resources/` 資料夾與 `examples/README.md` 的規則說明。`legacy-jsp-servlet-crud` 與 `legacy-spring-mvc-crud` 兩個前置基準專案不是 Spring Boot 專案，不適用這份對照（前者用純 JDBC、後者用 Spring XML 配置，兩者都沒有 `application.yml`）。
