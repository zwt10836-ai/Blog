package com.blog.module.article.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AuthorArticleListItem(
        Long id,
        String slug,
        String title,
        String articleStatus,
        String reviewStatus,
        Integer versionNo,
        Boolean pinned,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt,
        String reviewComment) {
}
