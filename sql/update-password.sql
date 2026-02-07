-- 更新所有用户密码为正确的 BCrypt 哈希
-- 新哈希由 BCryptPasswordEncoder 生成，对应密码 "123456"

USE emergency_supply;

-- 更新密码哈希
UPDATE sys_user SET password_hash = '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e';

-- 验证更新结果
SELECT id, username, password_hash, real_name, status FROM sys_user;
