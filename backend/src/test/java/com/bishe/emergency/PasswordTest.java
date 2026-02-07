package com.bishe.emergency;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码编码测试类
 */
public class PasswordTest {

    @Test
    public void testPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "123456";

        // 生成新的哈希
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("===========================================");
        System.out.println("密码: " + rawPassword);
        System.out.println("新生成的哈希: " + encodedPassword);
        System.out.println("===========================================");

        // 验证各种已知的哈希值
        String hash1 = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG";
        String hash2 = "$2a$10$7JDcBZFJehUCNu5M2N3XrOYq0JUJ1pkqI9sH.OMDlQ0F.W2JyZ.Uy";

        System.out.println("\n验证哈希值:");
        System.out.println("哈希1: " + hash1);
        System.out.println("  匹配: " + encoder.matches(rawPassword, hash1));
        System.out.println("哈希2: " + hash2);
        System.out.println("  匹配: " + encoder.matches(rawPassword, hash2));
        System.out.println("新哈希: " + encodedPassword);
        System.out.println("  匹配: " + encoder.matches(rawPassword, encodedPassword));

        System.out.println("\n===========================================");
        System.out.println("SQL更新命令:");
        System.out.println("UPDATE sys_user SET password_hash = '" + encodedPassword + "';");
        System.out.println("===========================================");
    }
}
