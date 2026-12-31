package com.blog.module.article.mapper;

import com.blog.module.article.entity.Article;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ArticleMapper {

    @Select("SELECT * FROM blog_article WHERE id = #{id}")
    Article findById(Long id);

    @Select("SELECT * FROM blog_article WHERE slug = #{slug}")
    Article findBySlug(String slug);

    @Insert("INSERT INTO blog_article (author_id, status, slug) VALUES (#{authorId}, 'draft', #{slug})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Article article);

    @Update("UPDATE blog_article SET current_version_id = #{versionId}, status = 'published', published_at = COALESCE(published_at, NOW()) WHERE id = #{id}")
    int publish(@Param("id") Long id, @Param("versionId") Long versionId);

    @Update("UPDATE blog_article SET status = 'offline' WHERE id = #{id}")
    int takeOffline(Long id);

    @Update("UPDATE blog_article SET pinned = #{pinned} WHERE id = #{id}")
    int updatePinned(@Param("id") Long id, @Param("pinned") boolean pinned);

    @Update("UPDATE blog_article SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementViewCount(Long id);

    @Update("UPDATE blog_article SET slug = #{slug} WHERE id = #{id}")
    int updateSlug(@Param("id") Long id, @Param("slug") String slug);

    @Select("SELECT COUNT(*) FROM blog_article WHERE slug = #{slug} AND (#{excludeId} IS NULL OR id != #{excludeId})")
    long countBySlug(@Param("slug") String slug, @Param("excludeId") Long excludeId);

    @Select("SELECT * FROM blog_article WHERE author_id = #{authorId} ORDER BY updated_at DESC")
    List<Article> findByAuthor(Long authorId);

    @Select("SELECT * FROM blog_article WHERE status = 'published' ORDER BY pinned DESC, published_at DESC")
    List<Article> findAllPublished();
}
