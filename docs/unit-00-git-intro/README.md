# Git 介紹

> **課程安排**：unit-00 現為 1 堂（3 小時）。Git 基礎請課前自學，課堂以示範與練習為主。

> 原始講義：https://hackmd.io/9H3GM37cSLiVhLgHZw1FXg

## 學習目標

- 理解版本控制的意義與集中式／分散式的差異
- 熟悉 Git 常用名詞與基本操作流程
- 能把專案建立遠端 Repository 並完成 push

## 課堂重點

- 版本控制可追蹤異動紀錄、回復到穩定版本、協助多人協作，遠端倉庫也兼具備份功能
- 集中式（如 SVN）仰賴單一中央伺服器；分散式（Git）每位開發者都有完整的版本庫副本，離線也能工作，分支也更靈活
- 本地倉庫由 `git init` 建立，存放在 `.git` 資料夾；遠端倉庫（GitHub／GitLab／Bitbucket）透過 push／pull 與本地同步
- 常見名詞：push、pull、checkout、commit、branch、merge、Pull Request（PR，用於提出合併請求供團隊審查）
- 圖形化工具：GitHub Desktop、Sourcetree
- 用 Sourcetree 連接 GitHub 時，建議在 GitHub 開發者設定產生 Personal Access Token（設定到期日與所需權限），並存放在 Sourcetree 的驗證設定中；不建議把 Token 直接寫進遠端網址
- `.gitignore` 用來排除暫存檔、建置產物、環境設定檔等不需要版控的檔案，支援萬用字元、目錄排除、例外規則等語法
- 建立遠端專案的流程：先在 GitHub 建立 Repository，clone 到本機，把專案檔案放進資料夾，再 commit + push

## 常見問題

- Token 不要寫死在遠端網址裡，交給憑證管理工具保存較安全
