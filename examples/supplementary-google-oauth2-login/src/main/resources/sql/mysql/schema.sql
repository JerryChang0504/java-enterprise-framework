-- 啟動時執行：先刪除舊表（有外鍵，需先刪子表），再重新建立
DROP TABLE IF EXISTS login_log;
DROP TABLE IF EXISTS app_user;

-- 使用者表：每位 Google 帳號對應一筆（以 google_sub 識別）
CREATE TABLE app_user (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    google_sub    VARCHAR(64)   NOT NULL COMMENT 'Google 帳號唯一識別碼（ID Token 的 sub）',
    email         VARCHAR(255)  NOT NULL COMMENT 'Google 帳號 Email',
    name          VARCHAR(255)  NULL     COMMENT '顯示名稱',
    picture_url   VARCHAR(512)  NULL     COMMENT '大頭貼網址',
    role          VARCHAR(20)   NOT NULL COMMENT '本地角色：ADMIN / USER',
    created_at    DATETIME      NOT NULL COMMENT '首次登入時間',
    last_login_at DATETIME      NOT NULL COMMENT '最近登入時間',
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_user_google_sub (google_sub)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 登入紀錄表：每次登入成功新增一筆
CREATE TABLE login_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    user_id    BIGINT       NOT NULL COMMENT '對應 app_user.id',
    login_at   DATETIME     NOT NULL COMMENT '登入時間',
    ip_address VARCHAR(64)  NULL     COMMENT '來源 IP',
    user_agent VARCHAR(255) NULL     COMMENT '瀏覽器 User-Agent',
    PRIMARY KEY (id),
    KEY idx_login_log_user_id (user_id),
    CONSTRAINT fk_login_log_user FOREIGN KEY (user_id) REFERENCES app_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
