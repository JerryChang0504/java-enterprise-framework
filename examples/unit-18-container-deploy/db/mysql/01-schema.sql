-- 建立 product 資料表。
-- 這個檔案掛載到 MySQL 容器的 /docker-entrypoint-initdb.d/，
-- 「第一次」建立資料庫（資料卷是空的）時會依檔名順序自動執行。
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS product (
    id          BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)   NOT NULL,
    description VARCHAR(500),
    price       DECIMAL(10, 2) NOT NULL,
    quantity    INT            NOT NULL DEFAULT 0,
    is_online   BOOLEAN        NOT NULL DEFAULT TRUE
);
