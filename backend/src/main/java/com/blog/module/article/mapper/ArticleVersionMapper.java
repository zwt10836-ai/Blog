package com.blog.module.article.mapper;

import com.blog.module.article.entity.ArticleVersion;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ArticleVersionMapper {

    @Select("SELECT * FROM blog_article_version WHERE id = #{id}")
    ArticleVersion findById(Long id);

    @Select("SELECT * FROM blog_article_version WHERE article_id = #{articleId} ORDER BY version_no DESC")
    List<ArticleVersion> findByArticleId(Long articleId);

    @Select("SELECT * FROM blog_article_version WHERE article_id = #{articleId} AND review_status = 'draft' ORDER BY version_no DESC LIMIT 1")
    ArticleVersion findDraftByArticleId(Long articleId);

    @Select("SELECT * FROM blog_article_version WHERE article_id = #{articleId} AND review_status = 'pending' ORDER BY version_no DESC LIMIT 1")
    ArticleVersion findPendingByArticleId(Long articleId);

    @Select("SELECT v.*, u.nickname AS author_name, a.slug AS article_slug FROM blog_article_version v " +
            "JOIN blog_article a ON a.id = v.article_id JOIN sys_user u ON u.id = a.author_id " +
            "WHERE v.review_status = 'pending' ORDER BY v.created_at ASC")
    List<java.util.Map<String, Object>> findPending();

    @Select("SELECT MAX(version_no) FROM blog_article_version WHERE article_id = #{articleId}")
    Integer findMaxVersionNo(Long articleId);

    @Insert("INSERT INTO blog_article_version (article_id, version_no, title, slug, summary, cover_image, content_md, content_html, category_id, review_status, word_count, reading_minutes) " +
            "VALUES (#{articleId}, #{versionNo}, #{title}, #{slug}, #{summary}, #{coverImage}, #{contentMd}, #{contentHtml}, #{categoryId}, #{reviewStatus}, #{wordCount}, #{readingMinutes})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ArticleVersion version);

    @Update("UPDATE blog_article_version SET title = #{title}, slug = #{slug}, summary = #{summary}, cover_image = #{coverImage}, content_md = #{contentMd}, content_html = #{contentHtml}, category_id = #{categoryId}, word_count = #{wordCount}, reading_minutes = #{readingMinutes} WHERE id = #{id}")
    int updateContent(ArticleVersion version);

    @Update("UPDATE blog_article_version SET review_status = #{status}, reviewer_id = #{reviewerId}, reviewed_at = NOW(), review_comment = #{reviewComment} WHERE id = #{id} AND (review_status = 'pending' OR (#{status} = 'pending' AND review_status = 'draft'))")
    int review(@Param("id") Long id, @Param("status") String status, @Param("reviewerId") Long reviewerId, @Param("reviewComment") String reviewComment);

    @Update("UPDATE blog_article_version SET review_status = 'draft' WHERE id = #{id} AND review_status = 'rejected'")
    int reopenDraft(@Param("id") Long id);
}

