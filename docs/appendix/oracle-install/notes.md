# 安裝 Oracle

> 原始講義：https://hackmd.io/lZ5BffQfQG2sVm104kr_gQ

## 學習目標

- 能在 Windows／Mac 上分別完成 Oracle 資料庫的安裝與基本使用者設定

## 課堂重點

- Windows：安裝 SQL Developer（依安裝精靈逐步完成），設定資料庫密碼時建議全部使用同一組密碼（講義示範用 `root`）以免日後忘記
- 安裝 SQL Developer 時如需指定 JDK 路徑請依版本調整；建立新連線時，先建立 SYS 連線並測試，再建立一般使用者並授權所有角色與管理權限，最後為該使用者建立專屬連線
- Mac：改用 Docker Desktop，clone `oracle/docker-images` 這個 GitHub repository，啟動 Oracle 19c 容器時對應埠號 1521、SID 設為 `ORCLCDB`
- 新增使用者：可用 `show pdbs`、`show con_name` 確認目前所在的容器；新增使用者必須在可插拔資料庫（如 `ORCLPDB1`）內執行，需先 `alter session set container=ORCLPDB1` 切換過去

## 常見問題

- Mac 版本的 SQL Developer 有時不會提示輸入帳密，會直接使用預設值（`system`／`oracle`）
- Oracle XE 架構分為根容器（CDB$ROOT）、唯讀種子（PDB$SEED）與可讀寫的可插拔資料庫（如 `ORCLPDB1`），新增使用者無法在根容器內進行，務必先切換到正確的 PDB
