package com.blog.module.auth;

import com.blog.module.auth.mapper.RefreshTokenMapper;
import com.blog.common.ApiResponse;
import com.blog.common.BusinessException;
import com.blog.module.user.entity.SysUser;
import com.blog.module.user.mapper.UserMapper;
import com.blog.security.JwtTokenProvider;
import com.blog.security.LoginUser;
import com.blog.security.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserMapper userMapper, RefreshTokenMapper refreshTokenMapper,
                          JwtTokenProvider tokenProvider, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.refreshTokenMapper = refreshTokenMapper;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        SysUser user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        String accessToken = tokenProvider.createAccessToken(user.getId(), user.getUsername(), roles);
        String refreshToken = issueRefreshToken(user.getId());

        addRefreshCookie(response, refreshToken, 7 * 24 * 60 * 60);
        return ApiResponse.ok(new LoginResponse(accessToken,
                tokenProvider.getAccessTokenValidityMillis() / 1000,
                toLoginUser(user, roles)));
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@CookieValue(name = "refresh_token", required = false) String refreshToken,
                                              HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        String tokenHash = sha256(refreshToken);
        RefreshTokenEntity stored = refreshTokenMapper.findValid(tokenHash);
        if (stored == null) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        SysUser user = userMapper.findById(stored.getUserId());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            refreshTokenMapper.revokeAllByUser(stored.getUserId());
            throw new BusinessException(401, "登录已过期，请重新登录");
        }

        refreshTokenMapper.revoke(tokenHash);
        List<String> roles = userMapper.findRoleCodesByUserId(user.getId());
        String accessToken = tokenProvider.createAccessToken(user.getId(), user.getUsername(), roles);
        String newRefreshToken = issueRefreshToken(user.getId());

        addRefreshCookie(response, newRefreshToken, 7 * 24 * 60 * 60);
        return ApiResponse.ok(new LoginResponse(accessToken,
                tokenProvider.getAccessTokenValidityMillis() / 1000,
                toLoginUser(user, roles)));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@CookieValue(name = "refresh_token", required = false) String refreshToken,
                                    HttpServletResponse response) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenMapper.revoke(sha256(refreshToken));
        }
        addRefreshCookie(response, "", 0);
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<LoginUser> me() {
        LoginUser user = SecurityUtils.getLoginUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return ApiResponse.ok(user);
    }

    private void addRefreshCookie(HttpServletResponse response, String token, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", token)
                .httpOnly(true)
                .path("/api/v1/auth")
                .maxAge(maxAgeSeconds)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String issueRefreshToken(Long userId) {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setUserId(userId);
        entity.setTokenHash(sha256(token));
        entity.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenMapper.insert(entity);
        return token;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private LoginUser toLoginUser(SysUser user, List<String> roles) {
        return new LoginUser(user.getId(), user.getUsername(), user.getNickname(), roles);
    }
}






