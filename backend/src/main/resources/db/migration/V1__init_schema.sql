-- Blog database schema, managed by Flyway.

CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)  NOT NULL,
    password        VARCHAR(100) NOT NULL,
    nickname        VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NULL,
    bio             VARCHAR(500) NULL,
    avatar          VARCHAR(255) NULL,
    enabled         TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sys_role (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    code       VARCHAR(30) NOT NULL,
    name       VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    KEY idx_user_role_role (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sys_refresh_token (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    user_id        BIGINT       NOT NULL,
    token_hash     VARCHAR(64)  NOT NULL,
    expires_at     DATETIME     NOT NULL,
    revoked        TINYINT(1)   NOT NULL DEFAULT 0,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token_hash (token_hash),
    KEY idx_refresh_token_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50)  NOT NULL,
    slug        VARCHAR(50)  NOT NULL,
    description VARCHAR(255) NULL,
    sort_order  INT          NOT NULL DEFAULT 0,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_tag (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL,
    slug       VARCHAR(50) NOT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_article (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    author_id              BIGINT       NOT NULL,
    current_version_id     BIGINT       NULL,
    status                 VARCHAR(20)  NOT NULL,
    slug                   VARCHAR(120) NOT NULL,
    pinned                 TINYINT(1)   NOT NULL DEFAULT 0,
    view_count             BIGINT       NOT NULL DEFAULT 0,
    published_at           DATETIME     NULL,
    created_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_slug (slug),
    KEY idx_article_author (author_id),
    KEY idx_article_status_published (status, published_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_article_version (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    article_id        BIGINT       NOT NULL,
    version_no        INT          NOT NULL,
    title             VARCHAR(200) NOT NULL,
    slug              VARCHAR(120) NOT NULL,
    summary           VARCHAR(500) NULL,
    cover_image       VARCHAR(255) NULL,
    content_md        LONGTEXT     NOT NULL,
    content_html      LONGTEXT     NOT NULL,
    category_id       BIGINT       NULL,
    review_status     VARCHAR(20)  NOT NULL,
    reviewer_id       BIGINT       NULL,
    reviewed_at       DATETIME     NULL,
    review_comment    VARCHAR(500) NULL,
    word_count        INT          NOT NULL DEFAULT 0,
    reading_minutes   INT          NOT NULL DEFAULT 0,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_version_article_no (article_id, version_no),
    KEY idx_version_review (review_status, created_at),
    KEY idx_version_category (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_article_review (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    version_id   BIGINT       NOT NULL,
    reviewer_id  BIGINT       NOT NULL,
    action       VARCHAR(20)  NOT NULL,
    comment      VARCHAR(500) NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_review_version (version_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_article_version_tag (
    version_id BIGINT NOT NULL,
    tag_id     BIGINT NOT NULL,
    PRIMARY KEY (version_id, tag_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_comment (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    article_id   BIGINT       NOT NULL,
    parent_id    BIGINT       NULL,
    nickname     VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) NULL,
    content      VARCHAR(1000) NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'pending',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_comment_article_status (article_id, status, created_at),
    KEY idx_comment_status (status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE blog_file (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    original_name  VARCHAR(255) NOT NULL,
    stored_name    VARCHAR(100) NOT NULL,
    path            VARCHAR(255) NOT NULL,
    content_type    VARCHAR(100) NOT NULL,
    size            BIGINT       NOT NULL,
    uploader_id     BIGINT       NOT NULL,
    article_version_id BIGINT   NULL,
    visibility      VARCHAR(20)  NOT NULL DEFAULT 'private',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_stored_name (stored_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sys_config (
    config_key   VARCHAR(50)  NOT NULL,
    config_value VARCHAR(1000) NOT NULL,
    PRIMARY KEY (config_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sys_operation_log (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    operator_id  BIGINT      NULL,
    action       VARCHAR(50) NOT NULL,
    target       VARCHAR(100) NULL,
    detail       VARCHAR(500) NULL,
    ip           VARCHAR(50) NULL,
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_log_created (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO sys_role (code, name) VALUES ('ADMIN', '管理员'), ('AUTHOR', '作者');
