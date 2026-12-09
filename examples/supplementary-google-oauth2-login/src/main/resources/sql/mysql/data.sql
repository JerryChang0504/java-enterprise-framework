-- 初始測試資料（google_sub 為假值，僅供啟動後直接瀏覽 /admin/users、/api/users 示範）
INSERT INTO app_user (id, google_sub, email, name, picture_url, role, created_at, last_login_at) VALUES
    (1, 'seed-sub-0001', 'admin@example.com', '示範管理員', NULL, 'ADMIN', '2026-01-05 09:00:00', '2026-03-01 10:30:00'),
    (2, 'seed-sub-0002', 'alice@example.com', '王小美', NULL, 'USER', '2026-01-10 14:20:00', '2026-02-20 08:15:00'),
    (3, 'seed-sub-0003', 'bob@example.com', '陳大明', NULL, 'USER', '2026-02-01 11:00:00', '2026-02-28 19:45:00');

INSERT INTO login_log (user_id, login_at, ip_address, user_agent) VALUES
    (1, '2026-01-05 09:00:00', '127.0.0.1', 'Mozilla/5.0 (seed)'),
    (1, '2026-03-01 10:30:00', '127.0.0.1', 'Mozilla/5.0 (seed)'),
    (2, '2026-01-10 14:20:00', '192.168.1.20', 'Mozilla/5.0 (seed)'),
    (2, '2026-02-20 08:15:00', '192.168.1.20', 'Mozilla/5.0 (seed)'),
    (3, '2026-02-01 11:00:00', '192.168.1.31', 'Mozilla/5.0 (seed)'),
    (3, '2026-02-28 19:45:00', '192.168.1.31', 'Mozilla/5.0 (seed)');
