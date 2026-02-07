-- ============================================
-- 修复用户登录密码脚本
-- 将所有用户的密码统一重置为: 123456
-- BCrypt Hash: $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG
-- ============================================

USE emergency_supply;

UPDATE sys_user 
SET password_hash = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'
WHERE status = 1;

SELECT '所有激活用户密码已重置为 123456' AS message;
