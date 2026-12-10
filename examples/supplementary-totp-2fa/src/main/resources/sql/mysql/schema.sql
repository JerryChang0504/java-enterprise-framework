-- 啟動時執行：先刪除舊表，再重新建立
DROP TABLE IF EXISTS app_user;

-- 使用者表：帳號密碼 + TOTP 設定
CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    username      VARCHAR(50)  NOT NULL COMMENT '登入帳號',
    password_hash VARCHAR(100) NOT NULL COMMENT '密碼的 BCrypt 雜湊（不存明碼）',
    totp_secret   VARCHAR(64)  NULL     COMMENT 'TOTP 共享密鑰（Base32）；尚未綁定為 NULL。示範用明碼存放，正式環境應加密',
    totp_enabled  TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否已啟用 TOTP 雙因素認證',
    created_at    DATETIME     NOT NULL COMMENT '建立時間',
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
