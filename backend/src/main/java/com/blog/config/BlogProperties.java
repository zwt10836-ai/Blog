package com.blog.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "blog")
public class BlogProperties {
    private final Jwt jwt = new Jwt();
    private final Upload upload = new Upload();
    private final Cors cors = new Cors();
    private final Frontend frontend = new Frontend();

    public Jwt getJwt() { return jwt; }
    public Upload getUpload() { return upload; }
    public Cors getCors() { return cors; }
    public Frontend getFrontend() { return frontend; }

    public static class Jwt {
        private String secret = "change-me-in-production-please-use-a-long-random-string-at-least-32-bytes";
        private java.time.Duration accessTokenValidity = java.time.Duration.ofMinutes(15);
        private java.time.Duration refreshTokenValidity = java.time.Duration.ofDays(7);
        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public java.time.Duration getAccessTokenValidity() { return accessTokenValidity; }
        public void setAccessTokenValidity(java.time.Duration accessTokenValidity) { this.accessTokenValidity = accessTokenValidity; }
        public java.time.Duration getRefreshTokenValidity() { return refreshTokenValidity; }
        public void setRefreshTokenValidity(java.time.Duration refreshTokenValidity) { this.refreshTokenValidity = refreshTokenValidity; }
    }

    public static class Upload {
        private String dir = "../blog-data/uploads";
        public String getDir() { return dir; }
        public void setDir(String dir) { this.dir = dir; }
    }

    public static class Cors {
        private String allowedOrigins = "http://localhost:3000";
        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Frontend {
        private String url = "http://localhost:3000";
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }
}
