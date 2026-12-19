INSERT INTO users (full_name, email, password_hash, role, created_at)
VALUES ('Admin User', 'admin@idempay.com', '$2a$10$XCxmRj.f.wDJFg3ZF8e4eO.xLwz.zr.yH4M3x.9lDlSJWpR.yLRKq', 'ADMIN', NOW());

INSERT INTO wallets (user_id, balance, version, created_at, updated_at)
VALUES (1, 0, 0, NOW(), NOW());