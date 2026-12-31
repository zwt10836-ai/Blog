package com.blog.module.category.mapper;

import com.blog.module.category.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CategoryMapper {

    @Select("SELECT * FROM blog_category ORDER BY sort_order, id")
    List<Category> findAll();

    @Select("SELECT * FROM blog_category WHERE id = #{id}")
    Category findById(Long id);

    @Select("SELECT * FROM blog_category WHERE slug = #{slug}")
    Category findBySlug(String slug);

    @Select("SELECT COUNT(*) FROM blog_category WHERE slug = #{slug}")
    long countBySlug(String slug);

    @Insert("INSERT INTO blog_category (name, slug, description, sort_order) VALUES (#{name}, #{slug}, #{description}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE blog_category SET name = #{name}, slug = #{slug}, description = #{description}, sort_order = #{sortOrder} WHERE id = #{id}")
    int update(Category category);

    @Delete("DELETE FROM blog_category WHERE id = #{id}")
    int deleteById(Long id);
}
