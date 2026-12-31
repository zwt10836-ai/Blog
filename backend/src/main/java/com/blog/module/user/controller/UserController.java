package com.blog.module.user.controller;

import com.blog.common.ApiResponse;
import com.blog.common.BusinessException;
import com.blog.module.user.entity.SysUser;
import com.blog.module.user.mapper.UserMapper;
import com.blog.security.SecurityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
public class UserController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ApiResponse<List<SysUser>> list() {
        requireAdmin();
        List<SysUser> users = userMapper.findAll();
        users.forEach(user -> user.setPassword(null));
        return ApiResponse.ok(users);
    }

    @PostMapping
    public ApiResponse<SysUser> create(@RequestBody SysUser input) {
        requireAdmin();
        if (input.getUsername() == null || input.getUsername().isBlank()) {
            throw new BusinessException("用户名不能为空");
        }
        if (input.getPassword() == null || input.getPassword().length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        if (userMapper.countByUsername(input.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(input.getUsername().trim());
        user.setNickname(input.getNickname() == null || input.getNickname().isBlank() ? user.getUsername() : input.getNickname());
        user.setEmail(input.getEmail());
        user.setBio(input.getBio());
        user.setPassword(passwordEncoder.encode(input.getPassword()));
        user.setEnabled(true);
        userMapper.insert(user);
        Long roleId = userMapper.findRoleIdByCode("AUTHOR");
        userMapper.insertUserRole(user.getId(), roleId);
        user.setPassword(null);
        return ApiResponse.ok(user);
    }

    @PostMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        requireAdmin();
        String password = body == null ? null : body.get("password");
        if (password == null || password.length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(password));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/enabled")
    public ApiResponse<Void> setEnabled(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        requireAdmin();
        Boolean enabled = body == null ? null : body.get("enabled");
        if (enabled == null) {
            throw new BusinessException("enabled 不能为空");
        }
        userMapper.updateEnabled(id, enabled);
        return ApiResponse.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }
}


