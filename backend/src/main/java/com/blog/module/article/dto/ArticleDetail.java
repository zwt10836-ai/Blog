package com.blog.module.article.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleDetail(
        Long id,
        String slug,
        String title,
        String summary,
        String coverImage,
        String contentHtml,
        String authorName,
        Long authorId,
        String authorBio,
        String categoryName,
        Long categoryId,
        List<String> tags,
        Integer wordCount,
        Integer readingMinutes,
        Long viewCount,
        Boolean pinned,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt) {
}
