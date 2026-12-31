package com.blog.module.file.mapper;

import com.blog.module.file.entity.BlogFile;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

public interface FileMapper {

    @Insert("INSERT INTO blog_file (original_name, stored_name, path, content_type, size, uploader_id, article_version_id, visibility) " +
            "VALUES (#{originalName}, #{storedName}, #{path}, #{contentType}, #{size}, #{uploaderId}, #{articleVersionId}, #{visibility})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BlogFile file);

    @Select("SELECT * FROM blog_file WHERE id = #{id}")
    BlogFile findById(Long id);

    @Select("SELECT * FROM blog_file WHERE stored_name = #{storedName}")
    BlogFile findByStoredName(String storedName);
}
