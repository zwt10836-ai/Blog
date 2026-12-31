package com.blog.module.article.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface ArticleReviewMapper {

    @Insert("INSERT INTO blog_article_review (version_id, reviewer_id, action, comment) VALUES (#{versionId}, #{reviewerId}, #{action}, #{comment})")
    int insert(@Param("versionId") Long versionId, @Param("reviewerId") Long reviewerId,
               @Param("action") String action, @Param("comment") String comment);

    @Select("SELECT id, version_id AS versionId, reviewer_id AS reviewerId, action, comment, created_at AS createdAt " +
            "FROM blog_article_review WHERE version_id = #{versionId} ORDER BY created_at DESC")
    List<Map<String, Object>> findByVersionId(Long versionId);
}
