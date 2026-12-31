package com.blog.module.category.controller;

import com.blog.common.ApiResponse;
import com.blog.common.BusinessException;
import com.blog.module.category.entity.Category;
import com.blog.module.category.mapper.CategoryMapper;
import com.blog.security.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public ApiResponse<List<Category>> list() {
        return ApiResponse.ok(categoryMapper.findAll());
    }

    @PostMapping
    public ApiResponse<Category> create(@RequestBody Category category) {
        requireAdmin();
        if (category.getName() == null || category.getName().isBlank()) {
            throw new BusinessException("分类名称不能为空");
        }
        if (category.getSlug() == null || category.getSlug().isBlank()) {
            category.setSlug(slugify(category.getName()));
        }
        if (categoryMapper.countBySlug(category.getSlug()) > 0) {
            throw new BusinessException("分类标识已存在");
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
        return ApiResponse.ok(category);
    }

    @PutMapping("/{id}")
    public ApiResponse<Category> update(@PathVariable Long id, @RequestBody Category category) {
        requireAdmin();
        Category existing = categoryMapper.findById(id);
        if (existing == null) {
            throw new BusinessException(404, "分类不存在");
        }
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        existing.setSortOrder(category.getSortOrder());
        if (category.getSlug() != null && !category.getSlug().isBlank()) {
            existing.setSlug(category.getSlug());
        }
        categoryMapper.update(existing);
        return ApiResponse.ok(existing);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        categoryMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }

    private String slugify(String value) {
        String cleaned = value.trim().toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("(^-|-$)", "");
        return cleaned.isEmpty() ? "category" : cleaned;
    }
}
