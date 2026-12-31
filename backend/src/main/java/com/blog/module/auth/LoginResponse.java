package com.blog.module.auth;

import java.util.List;

public record LoginResponse(String accessToken, long expiresIn, com.blog.security.LoginUser user) {
}
