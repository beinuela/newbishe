package com.bishe.emergency;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCrypt密码生成工具
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";

        // 生成新的hash
        String encodedPassword = encoder.encode(rawPassword);

        System.out.println("========================================");
        System.out.println("原始密码: " + rawPassword);
        System.out.println("新生成的BCrypt哈希:");
        System.out.println(encodedPassword);
        System.out.println("========================================");

        // 验证新生成的hash
        boolean matches = encoder.matches(rawPassword, encodedPassword);
        System.out.println("验证新hash: " + matches);

        // 生成SQL更新语句
        System.out.println("\n请在MySQL中执行以下SQL:");
        System.out.println("UPDATE sys_user SET password_hash = '" + encodedPassword + "';");
        System.out.println("========================================");
    }
}
