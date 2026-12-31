package com.blog.module.comment.mapper;

import com.blog.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

public interface CommentMapper {

    @Insert("INSERT INTO blog_comment (article_id, parent_id, nickname, email, content, status) " +
            "VALUES (#{articleId}, #{parentId}, #{nickname}, #{email}, #{content}, 'pending')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Select("SELECT * FROM blog_comment WHERE article_id = #{articleId} AND status = 'approved' ORDER BY created_at ASC")
    List<Comment> findApprovedByArticle(Long articleId);

    @Select("SELECT c.*, a.slug AS article_slug, v.title AS article_title FROM blog_comment c " +
            "JOIN blog_article a ON a.id = c.article_id " +
            "LEFT JOIN blog_article_version v ON v.id = a.current_version_id " +
            "WHERE c.status = 'pending' ORDER BY c.created_at ASC")
    List<Map<String, Object>> findPending();

    @Select("SELECT COUNT(*) FROM blog_comment WHERE status = 'pending'")
    long countPending();

    @Update("UPDATE blog_comment SET status = 'approved' WHERE id = #{id}")
    int approve(Long id);

    @Update("UPDATE blog_comment SET status = 'rejected' WHERE id = #{id}")
    int reject(Long id);

    @Delete("DELETE FROM blog_comment WHERE id = #{id}")
    int deleteById(Long id);
}
