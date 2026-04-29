package com.personnel.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具类，用于生成BCrypt加密的密码
 */
public class PasswordGenerator {

    public static void main(String[] args) {
        // 要加密的密码
        String password = "123456789";
        
        // 创建BCrypt密码编码器
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        // 生成加密密码
        String encodedPassword = passwordEncoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("BCrypt加密后的密码: " + encodedPassword);
        
        // 验证密码
        boolean matches = passwordEncoder.matches(password, encodedPassword);
        System.out.println("密码验证结果: " + matches);
    }
}