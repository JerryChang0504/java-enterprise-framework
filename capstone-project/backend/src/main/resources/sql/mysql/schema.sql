-- 【參考用，啟動時不會執行】MySQL 預設改由 Hibernate（ddl-auto=update）建表，這份是對應的 DDL，
-- 供閱讀、手動建表（例如自己用 MySQL 工具初始化）或正式環境改用 Flyway 時當基礎。
-- 手動執行時：先刪表（有外鍵，先刪子表），再重建
DROP TABLE IF EXISTS password_reset_token;
DROP TABLE IF EXISTS login_log;
DROP TABLE IF EXISTS product_category;
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    email         VARCHAR(100) NOT NULL COMMENT '登入 Email',
    password_hash VARCHAR(100) NOT NULL COMMENT '密碼的 BCrypt 雜湊（不存明碼）',
    name          VARCHAR(50)  NOT NULL COMMENT '顯示姓名',
    role          VARCHAR(20)  NOT NULL COMMENT 'USER 或 ADMIN',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE product (
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    name        VARCHAR(100)   NOT NULL COMMENT '商品名稱',
    price       DECIMAL(10, 2) NOT NULL COMMENT '單價',
    quantity    INT            NOT NULL COMMENT '庫存',
    online      TINYINT(1)     NOT NULL DEFAULT 1 COMMENT '是否上架',
    description VARCHAR(500)   NULL COMMENT '商品說明',
    PRIMARY KEY (id),
    CONSTRAINT ck_product_quantity CHECK (quantity >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE orders (
    id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    user_id      BIGINT         NOT NULL COMMENT '下單會員',
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '訂單總金額',
    status       VARCHAR(20)    NOT NULL COMMENT '訂單狀態',
    created_at   DATETIME       NOT NULL COMMENT '建立時間',
    PRIMARY KEY (id),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE order_item (
    id         BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    order_id   BIGINT         NOT NULL COMMENT '所屬訂單',
    product_id BIGINT         NOT NULL COMMENT '商品',
    quantity   INT            NOT NULL COMMENT '數量',
    unit_price DECIMAL(10, 2) NOT NULL COMMENT '下單當下單價',
    PRIMARY KEY (id),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE login_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    email      VARCHAR(100) NOT NULL COMMENT '嘗試登入的 Email（不存在的帳號也會記，所以不設外鍵）',
    success    TINYINT(1)   NOT NULL COMMENT '是否登入成功',
    reason     VARCHAR(30)  NULL COMMENT '失敗原因：UNKNOWN_EMAIL 或 BAD_PASSWORD',
    ip_address VARCHAR(45)  NULL COMMENT '來源 IP（IPv6 最長 45 字元）',
    created_at DATETIME     NOT NULL COMMENT '嘗試時間',
    PRIMARY KEY (id),
    KEY idx_login_log_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE category (
    id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    name VARCHAR(30) NOT NULL COMMENT '分類名稱',
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 商品與分類是多對多：一個商品可以有多個標籤，一個標籤可以掛在多個商品上
CREATE TABLE product_category (
    product_id  BIGINT NOT NULL COMMENT '商品',
    category_id BIGINT NOT NULL COMMENT '分類',
    PRIMARY KEY (product_id, category_id),
    CONSTRAINT fk_pc_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_pc_category FOREIGN KEY (category_id) REFERENCES category (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 忘記密碼的一次性 token：只存 SHA-256 雜湊，原文只出現在重設連結裡
CREATE TABLE password_reset_token (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    user_id    BIGINT      NOT NULL COMMENT '要重設密碼的會員',
    token_hash VARCHAR(64) NOT NULL COMMENT 'token 的 SHA-256 雜湊（十六進位）',
    expires_at DATETIME    NOT NULL COMMENT '到期時間',
    created_at DATETIME    NOT NULL COMMENT '建立時間',
    PRIMARY KEY (id),
    UNIQUE KEY uk_reset_token_hash (token_hash),
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
