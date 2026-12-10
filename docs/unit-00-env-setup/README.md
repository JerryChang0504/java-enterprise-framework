# 環境設定

> **課程安排**：unit-00 現為 1 堂（3 小時）。環境安裝請在課前自行完成，課堂以示範與排除問題為主；安裝步驟與附錄保留供你查閱。

> 原始講義：https://hackmd.io/If2NvpBQSIe5a76FRK97CA

## 學習目標

- 準備好後續課程所需的開發工具與環境
- 了解每個工具在開發流程中扮演的角色

## 課堂重點

- JDK：安裝 JDK 17
- IDE：**以 VS Code 為主要開發示範工具**，安裝 Extension Pack for Java + Spring Boot Extension Pack（後端）與原生的 React/JS 支援（前端），後端與前端可以在同一個編輯器內完成，不用切換工具
- IDE（相容示範）：另外安裝 **Spring Tool Suite (STS)**，僅用於示範與傳統 Eclipse 介面相容的操作流程，方便習慣 Eclipse 的學員對照；STS 本身就是基於 Eclipse 的 Spring 專用發行版，裝好即可直接匯入既有的 Eclipse/Maven 專案
- 建置工具：使用 Maven 管理專案
- 版本控制：使用 Git，搭配 Sourcetree 做圖形化操作
- 資料庫：依需求安裝 MySQL 或 Oracle（另有安裝教學），或使用免安裝的 H2
- 輔助工具：Postman（API 測試）、Notepad++（文字編輯）、WinMerge（檔案比對）

## 常見問題

- 這堂課是環境建置清單，沒有太多理論說明，請依序把工具裝好即可
- 資料庫安裝請參考 `docs/appendix/mysql-install` 或 `docs/appendix/oracle-install`
- **為什麼要裝兩套 IDE？** VS Code 是本課程實際開發、寫作業與期末專案的主力工具；STS 只是讓學員知道「如果換到傳統 Eclipse 體系的團隊，一樣看得懂、上手得了」，兩者開的是同一份 Maven 專案，課堂上不會要求兩邊都寫一樣的程式
