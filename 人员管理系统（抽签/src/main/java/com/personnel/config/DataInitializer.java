package com.personnel.config;

import com.personnel.entity.User;
import com.personnel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器，用于在应用启动时初始化默认用户
 */
@Component
public class DataInitializer implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 处理管理员用户
        User admin = userService.getUserByUsername("admin");
        if (admin == null) {
            // 创建管理员用户
            admin = new User();
            admin.setUsername("admin");
            admin.setRole("ADMIN");
            admin.setName("系统管理员");
            admin.setEnabled(true);
        }
        // 总是更新管理员密码为123456789
        admin.setPassword("123456789"); // 直接设置原始密码，saveUser方法会自动加密
        userService.saveUser(admin);
        System.out.println("管理员用户已创建/更新，用户名: admin，密码: 123456789");

        // 处理录入员用户
        User inputter = userService.getUserByUsername("inputter");
        if (inputter == null) {
            // 创建录入员用户
            inputter = new User();
            inputter.setUsername("inputter");
            inputter.setPassword("inputter123"); // 直接设置原始密码，saveUser方法会自动加密
            inputter.setRole("INPUTTER");
            inputter.setName("录入员");
            inputter.setEnabled(true);
            userService.saveUser(inputter);
            System.out.println("录入员用户已创建，用户名: inputter，密码: inputter123");
        } else {
            // 更新录入员用户的密码
            inputter.setPassword("inputter123"); // 直接设置原始密码，saveUser方法会自动加密
            userService.saveUser(inputter);
            System.out.println("录入员用户已更新，用户名: inputter，密码: inputter123");
        }
    }
}