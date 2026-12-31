package com.blog.security;

import com.blog.config.BlogProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final BlogProperties properties;

    public JwtTokenProvider(BlogProperties properties) {
        this.properties = properties;
        this.key = new SecretKeySpec(
                properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
    }

    public String createAccessToken(Long userId, String username, List<String> roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.getJwt().getAccessTokenValidity().toMillis());
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        return new LoginUser(userId, username, null, roles == null ? List.of() : roles);
    }

    public long getAccessTokenValidityMillis() {
        return properties.getJwt().getAccessTokenValidity().toMillis();
    }
}
