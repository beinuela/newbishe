package com.bishe.emergency;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 测试密码编码器 - 用于生成和验证 BCrypt 密码哈希
 */
public class PasswordEncoderTest {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "123456";

        // 生成新的哈希
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("===========================================");
        System.out.println("密码: " + rawPassword);
        System.out.println("新生成的哈希: " + encodedPassword);
        System.out.println("===========================================");

        // 验证各种已知的哈希值
        String[] hashes = {
                "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG", // 网上常见的 123456 哈希
                "$2a$10$7JDcBZFJehUCNu5M2N3XrOYq0JUJ1pkqI9sH.OMDlQ0F.W2JyZ.Uy", // update-password.sql 中的哈希
                encodedPassword // 刚生成的哈希
        };

        System.out.println("\n验证哈希值:");
        for (int i = 0; i < hashes.length; i++) {
            boolean matches = encoder.matches(rawPassword, hashes[i]);
            System.out.println((i + 1) + ". " + hashes[i]);
            System.out.println("   匹配结果: " + (matches ? "✓ 成功" : "✗ 失败"));
        }

        System.out.println("\n===========================================");
        System.out.println("请使用以下 SQL 更新密码:");
        System.out.println("UPDATE sys_user SET password_hash = '" + encodedPassword + "';");
        System.out.println("===========================================");
    }
}
