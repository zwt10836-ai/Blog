package com.blog.config;

import com.blog.module.user.entity.SysUser;
import com.blog.module.user.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userMapper.countByUsername("admin") == 0) {
                SysUser admin = new SysUser();
                admin.setUsername("admin");
                admin.setNickname("管理员");
                admin.setPassword(passwordEncoder.encode("admin123456"));
                admin.setEnabled(true);
                userMapper.insert(admin);
                Long roleId = userMapper.findRoleIdByCode("ADMIN");
                userMapper.insertUserRole(admin.getId(), roleId);
            }
        };
    }
}
