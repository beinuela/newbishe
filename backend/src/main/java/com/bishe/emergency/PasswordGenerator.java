package com.bishe.emergency;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCrypt瀵嗙爜鐢熸垚宸ュ叿
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";

        // 鐢熸垚鏂扮殑hash
        String encodedPassword = encoder.encode(rawPassword);

        System.out.println("========================================");
        System.out.println("鍘熷瀵嗙爜: " + rawPassword);
        System.out.println("鏂扮敓鎴愮殑BCrypt鍝堝笇:");
        System.out.println(encodedPassword);
        System.out.println("========================================");

        // 楠岃瘉鏂扮敓鎴愮殑hash
        boolean matches = encoder.matches(rawPassword, encodedPassword);
        System.out.println("楠岃瘉鏂癶ash: " + matches);

        // 鐢熸垚SQL鏇存柊璇彞
        System.out.println("\n璇峰湪MySQL涓墽琛屼互涓婼QL:");
        System.out.println("UPDATE sys_user SET password_hash = '" + encodedPassword + "';");
        System.out.println("========================================");
    }
}
