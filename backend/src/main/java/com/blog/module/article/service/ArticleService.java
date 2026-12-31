package com.blog.module.article.service;

import com.blog.common.BusinessException;
import com.blog.module.article.dto.ArticleDetail;
import com.blog.module.article.dto.ArticleListItem;
import com.blog.module.article.dto.ArticleSaveRequest;
import com.blog.module.article.dto.AuthorArticleListItem;
import com.blog.module.article.entity.Article;
import com.blog.module.article.entity.ArticleVersion;
import com.blog.module.article.mapper.ArticleMapper;
import com.blog.module.article.mapper.ArticleReviewMapper;
import com.blog.module.article.mapper.ArticleVersionMapper;
import com.blog.module.category.entity.Category;
import com.blog.module.category.mapper.CategoryMapper;
import com.blog.module.tag.entity.Tag;
import com.blog.module.tag.mapper.TagMapper;
import com.blog.module.user.entity.SysUser;
import com.blog.module.user.mapper.UserMapper;
import com.blog.security.LoginUser;
import com.blog.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

@Service
public class ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleVersionMapper versionMapper;
    private final ArticleReviewMapper reviewMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final MarkdownService markdownService;

    public ArticleService(ArticleMapper articleMapper, ArticleVersionMapper versionMapper,
                          ArticleReviewMapper reviewMapper, TagMapper tagMapper,
                          CategoryMapper categoryMapper, UserMapper userMapper,
                          MarkdownService markdownService) {
        this.articleMapper = articleMapper;
        this.versionMapper = versionMapper;
        this.reviewMapper = reviewMapper;
        this.tagMapper = tagMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.markdownService = markdownService;
    }

    @Transactional
    public ArticleVersion createArticle(ArticleSaveRequest request) {
        LoginUser user = requireLogin();
        Article article = new Article();
        article.setAuthorId(user.id());
        article.setStatus("draft");
        article.setSlug(uniqueSlug(request.getTitle(), null));
        articleMapper.insert(article);

        ArticleVersion version = buildVersion(article.getId(), 1, request, "draft");
        versionMapper.insert(version);
        saveVersionTags(version.getId(), request.getTags());
        return version;
    }

    @Transactional
    public ArticleVersion saveDraft(Long articleId, ArticleSaveRequest request) {
        LoginUser user = requireLogin();
        Article article = requireOwnedArticle(articleId, user);
        ArticleVersion draft = versionMapper.findDraftByArticleId(articleId);
        if (draft == null) {
            int nextNo = nextVersionNo(articleId);
            draft = buildVersion(articleId, nextNo, request, "draft");
            versionMapper.insert(draft);
        } else {
            applyRequest(draft, request);
            versionMapper.updateContent(draft);
        }
        saveVersionTags(draft.getId(), request.getTags());
        articleMapper.updateSlug(articleId, draft.getSlug());
        return draft;
    }

    @Transactional
    public ArticleVersion submitForReview(Long articleId) {
        LoginUser user = requireLogin();
        requireOwnedArticle(articleId, user);
        ArticleVersion draft = versionMapper.findDraftByArticleId(articleId);
        if (draft == null) {
            throw new BusinessException("没有可提交的草稿");
        }
        versionMapper.review(draft.getId(), "pending", null, null);
        return versionMapper.findById(draft.getId());
    }

    @Transactional
    public ArticleVersion approve(Long versionId) {
        requireAdmin();
        ArticleVersion version = versionMapper.findById(versionId);
        if (version == null || !"pending".equals(version.getReviewStatus())) {
            throw new BusinessException("稿件不存在或已被处理");
        }
        Article article = articleMapper.findById(version.getArticleId());
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        versionMapper.review(versionId, "approved", SecurityUtils.getUserId(), null);
        articleMapper.publish(article.getId(), versionId);
        articleMapper.updateSlug(article.getId(), version.getSlug());
        reviewMapper.insert(versionId, SecurityUtils.getUserId(), "approve", null);
        return versionMapper.findById(versionId);
    }

    @Transactional
    public void reject(Long versionId, String comment) {
        requireAdmin();
        ArticleVersion reviewee = versionMapper.findById(versionId);
        if (reviewee == null || !"pending".equals(reviewee.getReviewStatus())) {
            throw new BusinessException("稿件不存在或已被处理");
        }
        versionMapper.review(versionId, "rejected", SecurityUtils.getUserId(), comment);
        reviewMapper.insert(versionId, SecurityUtils.getUserId(), "reject", comment);
    }

    @Transactional
    public void takeOffline(Long articleId) {
        requireAdmin();
        Article article = articleMapper.findById(articleId);
        if (article == null || !"published".equals(article.getStatus())) {
            throw new BusinessException("文章不存在或未发布");
        }
        articleMapper.takeOffline(articleId);
    }

    public List<ArticleListItem> listPublished(int page, int size, String keyword, Long categoryId, Long tagId) {
        int offset = Math.max(page - 1, 0) * size;
        List<Article> articles = articleMapper.findAllPublished();
        List<ArticleListItem> filtered = new ArrayList<>();
        for (Article article : articles) {
            if (article.getCurrentVersionId() == null) {
                continue;
            }
            ArticleVersion version = versionMapper.findById(article.getCurrentVersionId());
            if (version == null) {
                continue;
            }
            if (!matches(version, keyword, categoryId, tagId)) {
                continue;
            }
            filtered.add(toListItem(article, version));
        }
        int from = Math.min(offset, filtered.size());
        int to = Math.min(offset + size, filtered.size());
        return filtered.subList(from, to);
    }

    public long countPublished(String keyword, Long categoryId, Long tagId) {
        long count = 0;
        for (Article article : articleMapper.findAllPublished()) {
            if (article.getCurrentVersionId() == null) {
                continue;
            }
            ArticleVersion version = versionMapper.findById(article.getCurrentVersionId());
            if (version != null && matches(version, keyword, categoryId, tagId)) {
                count++;
            }
        }
        return count;
    }

    public ArticleDetail getPublishedBySlug(String slug) {
        Article article = articleMapper.findBySlug(slug);
        if (article == null || !"published".equals(article.getStatus()) || article.getCurrentVersionId() == null) {
            throw new BusinessException(404, "文章不存在");
        }
        ArticleVersion version = versionMapper.findById(article.getCurrentVersionId());
        if (version == null) {
            throw new BusinessException(404, "文章不存在");
        }
        articleMapper.incrementViewCount(article.getId());
        SysUser author = userMapper.findById(article.getAuthorId());
        Category category = version.getCategoryId() == null ? null : categoryMapper.findById(version.getCategoryId());
        List<String> tagNames = tagMapper.findByVersionId(version.getId()).stream().map(Tag::getName).toList();
        return new ArticleDetail(
                article.getId(), article.getSlug(), version.getTitle(), version.getSummary(), version.getCoverImage(),
                version.getContentHtml(), author == null ? null : author.getNickname(), article.getAuthorId(),
                author == null ? null : author.getBio(), category == null ? null : category.getName(),
                version.getCategoryId(), tagNames, version.getWordCount(), version.getReadingMinutes(),
                article.getViewCount() + 1, article.getPinned(), article.getPublishedAt(), version.getUpdatedAt());
    }

    public List<AuthorArticleListItem> listMine(int page, int size, Long authorId, boolean admin) {
        List<Article> articles = admin ? articleMapper.findByAuthor(authorId) : articleMapper.findByAuthor(SecurityUtils.getUserId());
        List<AuthorArticleListItem> items = new ArrayList<>();
        for (Article article : articles) {
            ArticleVersion current = article.getCurrentVersionId() == null ? null : versionMapper.findById(article.getCurrentVersionId());
            ArticleVersion draft = versionMapper.findDraftByArticleId(article.getId());
            ArticleVersion pending = versionMapper.findPendingByArticleId(article.getId());
            ArticleVersion reference = pending != null ? pending : draft != null ? draft : current;
            if (reference == null) {
                continue;
            }
            items.add(new AuthorArticleListItem(
                    article.getId(), article.getSlug(), reference.getTitle(), article.getStatus(),
                    reference.getReviewStatus(), reference.getVersionNo(), article.getPinned(),
                    article.getPublishedAt(), reference.getUpdatedAt(), reference.getReviewComment()));
        }
        int offset = Math.max(page - 1, 0) * size;
        int from = Math.min(offset, items.size());
        int to = Math.min(offset + size, items.size());
        return items.subList(from, to);
    }

    public long countMine(Long authorId, boolean admin) {
        return listMine(1, Integer.MAX_VALUE, authorId, admin).size();
    }

    public ArticleVersion findDraft(Long articleId) {
        LoginUser user = requireLogin();
        requireOwnedArticle(articleId, user);
        return versionMapper.findDraftByArticleId(articleId);
    }

    public List<java.util.Map<String, Object>> findPendingReviews() {
        requireAdmin();
        return versionMapper.findPending();
    }

    public ArticleVersion findVersionForReview(Long versionId) {
        requireAdmin();
        ArticleVersion version = versionMapper.findById(versionId);
        if (version == null) {
            throw new BusinessException(404, "稿件不存在");
        }
        return version;
    }

    public ArticleVersion reopenRejectedDraft(Long articleId) {
        LoginUser user = requireLogin();
        requireOwnedArticle(articleId, user);
        ArticleVersion rejected = versionMapper.findByArticleId(articleId).stream()
                .filter(v -> "rejected".equals(v.getReviewStatus()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("没有可修改的驳回稿件"));
        versionMapper.reopenDraft(rejected.getId());
        return versionMapper.findById(rejected.getId());
    }

    private boolean matches(ArticleVersion version, String keyword, Long categoryId, Long tagId) {
        if (keyword != null && !keyword.isBlank()) {
            String needle = keyword.trim().toLowerCase(Locale.ROOT);
            String haystack = (version.getTitle() + " " + version.getSummary() + " " + version.getContentMd()).toLowerCase(Locale.ROOT);
            if (!haystack.contains(needle)) {
                return false;
            }
        }
        if (categoryId != null && !categoryId.equals(version.getCategoryId())) {
            return false;
        }
        if (tagId != null) {
            boolean tagged = tagMapper.findByVersionId(version.getId()).stream().anyMatch(tag -> tag.getId().equals(tagId));
            if (!tagged) {
                return false;
            }
        }
        return true;
    }

    private ArticleListItem toListItem(Article article, ArticleVersion version) {
        SysUser author = userMapper.findById(article.getAuthorId());
        Category category = version.getCategoryId() == null ? null : categoryMapper.findById(version.getCategoryId());
        List<String> tagNames = tagMapper.findByVersionId(version.getId()).stream().map(Tag::getName).toList();
        return new ArticleListItem(
                article.getId(), article.getSlug(), version.getTitle(), version.getSummary(), version.getCoverImage(),
                author == null ? null : author.getNickname(), article.getAuthorId(),
                category == null ? null : category.getName(), tagNames, version.getReadingMinutes(),
                article.getViewCount(), article.getPinned(), article.getPublishedAt());
    }

    private ArticleVersion buildVersion(Long articleId, int versionNo, ArticleSaveRequest request, String status) {
        ArticleVersion version = new ArticleVersion();
        version.setArticleId(articleId);
        version.setVersionNo(versionNo);
        applyRequest(version, request);
        version.setReviewStatus(status);
        return version;
    }

    private void applyRequest(ArticleVersion version, ArticleSaveRequest request) {
        version.setTitle(request.getTitle().trim());
        version.setSummary(request.getSummary() == null ? "" : request.getSummary().trim());
        version.setCoverImage(request.getCoverImage());
        version.setContentMd(request.getContentMd());
        version.setContentHtml(markdownService.render(request.getContentMd()));
        version.setCategoryId(request.getCategoryId());
        version.setSlug(uniqueSlug(request.getTitle(), version.getArticleId()));
        String plain = request.getContentMd().replaceAll("[#>*`_\\[\\]()~-]", " ");
        version.setWordCount(plain.trim().isEmpty() ? 0 : plain.trim().split("\\s+").length);
        version.setReadingMinutes(Math.max(1, (int) Math.ceil(version.getWordCount() / 200.0)));
    }

    private int nextVersionNo(Long articleId) {
        Integer maxNo = versionMapper.findMaxVersionNo(articleId);
        return maxNo == null ? 1 : maxNo + 1;
    }

    private void saveVersionTags(Long versionId, List<String> tagNames) {
        tagMapper.deleteVersionTags(versionId);
        if (tagNames == null) {
            return;
        }
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String name : tagNames) {
            if (name == null || name.isBlank()) {
                continue;
            }
            unique.add(name.trim());
        }
        for (String name : unique) {
            String slug = slugify(name);
            Tag tag = tagMapper.findBySlug(slug);
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tag.setSlug(slug);
                tagMapper.insert(tag);
            }
            tagMapper.insertVersionTag(versionId, tag.getId());
        }
    }

    private String uniqueSlug(String title, Long articleId) {
        String base = slugify(title);
        String slug = base;
        int suffix = 2;
        while (articleMapper.countBySlug(slug, articleId) > 0) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }

    private String slugify(String value) {
        String cleaned = value.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("(^-|-$)", "")
                .replaceAll("-{2,}", "-");
        return cleaned.isEmpty() ? "article" : cleaned;
    }

    private Article requireOwnedArticle(Long articleId, LoginUser user) {
        Article article = articleMapper.findById(articleId);
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }
        if (!article.getAuthorId().equals(user.id()) && !user.isAdmin()) {
            throw new BusinessException(403, "只能操作自己的文章");
        }
        return article;
    }

    private LoginUser requireLogin() {
        LoginUser user = SecurityUtils.getLoginUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }

    private void requireAdmin() {
        LoginUser user = requireLogin();
        if (!user.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }
}

