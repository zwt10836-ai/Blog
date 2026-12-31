package com.blog.module.comment.controller;

import com.blog.common.ApiResponse;
import com.blog.common.BusinessException;
import com.blog.module.comment.entity.Comment;
import com.blog.module.comment.mapper.CommentMapper;
import com.blog.module.article.entity.Article;
import com.blog.module.article.mapper.ArticleMapper;
import com.blog.security.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CommentController {

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;

    public CommentController(CommentMapper commentMapper, ArticleMapper articleMapper) {
        this.commentMapper = commentMapper;
        this.articleMapper = articleMapper;
    }

    @GetMapping("/articles/{articleId}/comments")
    public ApiResponse<List<Comment>> list(@PathVariable Long articleId) {
        return ApiResponse.ok(commentMapper.findApprovedByArticle(articleId));
    }

    @PostMapping("/articles/{articleId}/comments")
    public ApiResponse<Void> create(@PathVariable Long articleId, @RequestBody Comment comment) {
        Article article = articleMapper.findById(articleId);
        if (article == null || !"published".equals(article.getStatus())) {
            throw new BusinessException(404, "文章不存在");
        }
        if (comment.getNickname() == null || comment.getNickname().isBlank()) {
            throw new BusinessException("昵称不能为空");
        }
        if (comment.getContent() == null || comment.getContent().isBlank()) {
            throw new BusinessException("评论内容不能为空");
        }
        comment.setArticleId(articleId);
        commentMapper.insert(comment);
        return ApiResponse.ok();
    }

    @GetMapping("/admin/comments")
    public ApiResponse<List<Map<String, Object>>> pending() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
        return ApiResponse.ok(commentMapper.findPending());
    }

    @PostMapping("/admin/comments/{id}/approve")
    public ApiResponse<Void> approve(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
        commentMapper.approve(id);
        return ApiResponse.ok();
    }

    @PostMapping("/admin/comments/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
        commentMapper.reject(id);
        return ApiResponse.ok();
    }

    @DeleteMapping("/admin/comments/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
        commentMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
