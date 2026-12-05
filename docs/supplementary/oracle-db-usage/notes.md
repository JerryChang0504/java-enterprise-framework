# Oracle 資料庫使用設定

> 原始講義：https://hackmd.io/@Guybrush/BJMgt8d3ke

## 學習目標

- 能在 Spring/JPA 專案中完成 Oracle 資料庫連線設定
- 理解用 Sequence 產生主鍵的寫法

## 課堂重點

- 依賴：加入 `ojdbc11`（`com.oracle.database.jdbc`），scope 設為 `runtime`
- 連線設定：在 YAML 或 properties 設定 datasource URL、帳密、驅動類別（`oracle.jdbc.OracleDriver`）；`ddl-auto` 設為 `none` 避免 Hibernate 改動 schema，開啟 `show-sql` 方便除錯；Oracle 11g XE 的 URL 格式不同，需用 `jdbc:oracle:thin:@localhost:1521:xe`
- Entity 使用 Sequence 設定主鍵：`@GeneratedValue` 搭配 `GenerationType.SEQUENCE`，`generator` 名稱要與 `@SequenceGenerator` 的 `name` 一致；`sequenceName` 對應資料庫既有的序列（範例為 `USER_SEQ`）；`allocationSize = 1` 代表每次只向序列要一個值
- 資料庫序列必須事先建立好，例如 `START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE`；序列的 `INCREMENT BY` 必須與 Entity 的 `allocationSize` 一致，否則主鍵會跳號或衝突

## 常見問題

- `allocationSize` 與資料庫序列的 `INCREMENT BY` 沒對齊，是造成主鍵不連續或衝突最常見的原因
