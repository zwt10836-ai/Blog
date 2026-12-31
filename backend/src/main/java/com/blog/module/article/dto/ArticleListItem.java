package com.blog.module.article.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleListItem(
        Long id,
        String slug,
        String title,
        String summary,
        String coverImage,
        String authorName,
        Long authorId,
        String categoryName,
        List<String> tags,
        Integer readingMinutes,
        Long viewCount,
        Boolean pinned,
        LocalDateTime publishedAt) {
}
