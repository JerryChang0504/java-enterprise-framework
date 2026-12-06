# application.yml 與 application.properties 對照

## 學習目標

- 看懂 Spring Boot 兩種設定檔格式（YAML／Properties）彼此的對應寫法
- 知道兩個檔案同時存在時，Spring Boot 實際上以哪一份為準
- 知道為什麼本課程最終只保留 `.properties`、不再兩種格式並存

## 為什麼這份文件還留著，但範例裡已經看不到 `application.yml`

業界專案兩種格式都還在用：較舊的專案、偏好「扁平、一行一設定」風格的團隊常用 `.properties`；需要巢狀結構、陣列、較不易打錯字的team常用 `.yml`。本課程原本從 `unit-01` 開始的每個 Spring Boot 範例都同時附上 `application.yml` 與 `application.properties`，讓學員兩種語法都看得懂、換工作或接手舊專案時不會因為格式不熟而卡關——但實際維護後發現兩個檔案各自獨立、沒有單一事實來源，容易長期不同步（見下方「課堂重點」），所以後來把每個範例的 `application.yml`（含 `application-mysql.yml`／`application-oracle.yml` 等 profile 檔）都移除了，**現在範例裡只剩 `application.properties`**。這份文件保留下來，純粹作為「看得懂別人專案裡的 `.yml`」的語法對照教材，不代表本課程的範例還會提供 `.yml` 版本。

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

對照本課程過去實際用過的例子（`unit-04-layering-jpa`，`.yml` 版本現已從範例移除，以下僅作語法示範保留）：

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

白話來說：**同一個資料夾下，如果 `application.properties` 跟 `application.yml` 都有同一個 key，`.properties` 裡的值會蓋過 `.yml` 裡的值**。這正是本課程後來決定「只留 `.properties`、把 `.yml` 拿掉」的理由之一：既然 `.yml` 本來就不是實際生效的那份，長期維護兩份檔案只會增加對不上的風險，不如直接只留一份。

## 為什麼最後選擇只留 `.properties`、不再兩種並存

本課程曾經讓每個範例同時維護 `application.yml` 與 `application.properties`，但這種做法**沒有單一事實來源（single source of truth）**：往後如果要改設定（例如換一個 port、調整某個 datasource 參數），理論上兩邊都要改，不然兩個檔案會漸漸不同步——而且因為 `.properties` 才是實際生效的那份，如果只改了 `.yml` 沒改 `.properties`，看起來改了設定、實際上完全沒生效，很容易誤導除錯方向。

正式專案（不是教學範例）本來就建議整個專案只選一種格式、不要兩種並存；本課程後來也採用同樣的原則，把範例裡的 `.yml` 全部移除，只保留 `.properties` 作為真正會生效、需要維護的那一份。這份文件裡的語法對照表與範例，仍然保留下來作為「看得懂別人專案或未來想用 YAML 時該怎麼寫」的參考教材。

## 本課程涵蓋範圍

從 `unit-01-spring-intro` 到 `unit-10-spring-batch`（含 `exp-login-lab`、`exp-book-lab`、`unit-03b-lombok`、`unit-06b-swagger`，以及各專案的 `mysql`／`oracle` profile 檔）現在都只有 `application.properties`（及對應 profile 檔），沒有 `application.yml`，詳見各範例自己的 `src/main/resources/` 資料夾與 `examples/README.md` 的規則說明。`legacy-jsp-servlet-crud` 與 `legacy-spring-mvc-crud` 兩個前置基準專案不是 Spring Boot 專案，從一開始就不適用這份對照（前者用純 JDBC、後者用 Spring XML 配置，兩者都沒有 `application.yml`）。
