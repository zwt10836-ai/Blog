package com.blog.module.tag.mapper;

import com.blog.module.tag.entity.Tag;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TagMapper {

    @Select("SELECT * FROM blog_tag ORDER BY name")
    List<Tag> findAll();

    @Select("SELECT * FROM blog_tag WHERE id = #{id}")
    Tag findById(Long id);

    @Select("SELECT * FROM blog_tag WHERE slug = #{slug}")
    Tag findBySlug(String slug);

    @Select("SELECT t.* FROM blog_tag t JOIN blog_article_version_tag vt ON vt.tag_id = t.id WHERE vt.version_id = #{versionId} ORDER BY t.name")
    List<Tag> findByVersionId(Long versionId);

    @Insert("INSERT INTO blog_tag (name, slug) VALUES (#{name}, #{slug})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tag tag);

    @org.apache.ibatis.annotations.Insert("INSERT INTO blog_article_version_tag (version_id, tag_id) VALUES (#{versionId}, #{tagId})")
    int insertVersionTag(@org.apache.ibatis.annotations.Param("versionId") Long versionId, @org.apache.ibatis.annotations.Param("tagId") Long tagId);

    @org.apache.ibatis.annotations.Delete("DELETE FROM blog_article_version_tag WHERE version_id = #{versionId}")
    int deleteVersionTags(Long versionId);

    @Select("SELECT COUNT(*) FROM blog_tag WHERE slug = #{slug}")
    long countBySlug(String slug);
}
