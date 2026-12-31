package com.blog.module.article.controller;

import com.blog.common.ApiResponse;
import com.blog.common.PageResult;
import com.blog.module.article.dto.ArticleDetail;
import com.blog.module.article.dto.ArticleListItem;
import com.blog.module.article.dto.ArticleSaveRequest;
import com.blog.module.article.dto.AuthorArticleListItem;
import com.blog.module.article.entity.ArticleVersion;
import com.blog.module.article.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles")
    public ApiResponse<PageResult<ArticleListItem>> list(@RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "10") int size,
                                                         @RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) Long categoryId,
                                                         @RequestParam(required = false) Long tagId) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        List<ArticleListItem> items = articleService.listPublished(page, safeSize, keyword, categoryId, tagId);
        long total = articleService.countPublished(keyword, categoryId, tagId);
        return ApiResponse.ok(new PageResult<>(items, total, page, safeSize));
    }

    @GetMapping("/articles/{id}")
    public ApiResponse<ArticleDetail> detail(@PathVariable Long id) {
        return ApiResponse.ok(articleService.getPublishedBySlug(String.valueOf(id)));
    }

    @GetMapping("/articles/slug/{slug}")
    public ApiResponse<ArticleDetail> detailBySlug(@PathVariable String slug) {
        return ApiResponse.ok(articleService.getPublishedBySlug(slug));
    }

    @PostMapping("/author/articles")
    public ApiResponse<Map<String, Object>> create(@Valid @RequestBody ArticleSaveRequest request) {
        ArticleVersion version = articleService.createArticle(request);
        return ApiResponse.ok(Map.of("articleId", version.getArticleId(), "versionId", version.getId()));
    }

    @PutMapping("/author/articles/{id}/draft")
    public ApiResponse<Map<String, Object>> saveDraft(@PathVariable Long id, @Valid @RequestBody ArticleSaveRequest request) {
        ArticleVersion version = articleService.saveDraft(id, request);
        return ApiResponse.ok(Map.of("articleId", version.getArticleId(), "versionId", version.getId()));
    }

    @PostMapping("/author/articles/{id}/submit")
    public ApiResponse<Void> submit(@PathVariable Long id) {
        articleService.submitForReview(id);
        return ApiResponse.ok();
    }

    @GetMapping("/author/articles")
    public ApiResponse<PageResult<AuthorArticleListItem>> mine(@RequestParam(defaultValue = "1") int page,
                                                               @RequestParam(defaultValue = "10") int size,
                                                               @RequestParam(required = false) Long authorId) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        boolean admin = com.blog.security.SecurityUtils.isAdmin();
        if (authorId != null && !admin) {
            throw new com.blog.common.BusinessException(403, "只能查看自己的文章");
        }
        List<AuthorArticleListItem> items = articleService.listMine(page, safeSize, authorId, admin);
        long total = articleService.countMine(authorId, admin);
        return ApiResponse.ok(new PageResult<>(items, total, page, safeSize));
    }

    @GetMapping("/author/articles/{id}/draft")
    public ApiResponse<ArticleVersion> draft(@PathVariable Long id) {
        ArticleVersion draft = articleService.findDraft(id);
        if (draft == null) {
            throw new com.blog.common.BusinessException(404, "没有可编辑的草稿");
        }
        return ApiResponse.ok(draft);
    }

    @PostMapping("/author/articles/{id}/reopen")
    public ApiResponse<Void> reopen(@PathVariable Long id) {
        articleService.reopenRejectedDraft(id);
        return ApiResponse.ok();
    }

    @GetMapping("/admin/reviews")
    public ApiResponse<List<Map<String, Object>>> reviews() {
        return ApiResponse.ok(articleService.findPendingReviews());
    }

    @GetMapping("/admin/versions/{id}")
    public ApiResponse<ArticleVersion> version(@PathVariable Long id) {
        return ApiResponse.ok(articleService.findVersionForReview(id));
    }

    @PostMapping("/admin/versions/{id}/approve")
    public ApiResponse<Void> approve(@PathVariable Long id) {
        articleService.approve(id);
        return ApiResponse.ok();
    }

    @PostMapping("/admin/versions/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        articleService.reject(id, body == null ? null : body.get("comment"));
        return ApiResponse.ok();
    }

    @PostMapping("/admin/articles/{id}/offline")
    public ApiResponse<Void> offline(@PathVariable Long id) {
        articleService.takeOffline(id);
        return ApiResponse.ok();
    }
}

