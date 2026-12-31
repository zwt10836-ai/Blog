package com.blog.module.tag.controller;

import com.blog.common.ApiResponse;
import com.blog.module.tag.entity.Tag;
import com.blog.module.tag.mapper.TagMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {

    private final TagMapper tagMapper;

    public TagController(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @GetMapping
    public ApiResponse<List<Tag>> list() {
        return ApiResponse.ok(tagMapper.findAll());
    }
}
