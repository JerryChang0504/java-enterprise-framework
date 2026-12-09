-- 應用關閉時由 DatabaseShutdownCleaner 執行：刪除本範例建立的資料表（先子表後父表）
DROP TABLE IF EXISTS login_log;
DROP TABLE IF EXISTS app_user;
