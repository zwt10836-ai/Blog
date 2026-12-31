package com.blog.module.file.controller;

import com.blog.common.ApiResponse;
import com.blog.common.BusinessException;
import com.blog.config.BlogProperties;
import com.blog.module.file.entity.BlogFile;
import com.blog.module.file.mapper.FileMapper;
import com.blog.security.SecurityUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private final FileMapper fileMapper;
    private final BlogProperties properties;

    public FileController(FileMapper fileMapper, BlogProperties properties) {
        this.fileMapper = fileMapper;
        this.properties = properties;
    }

    @PostMapping
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (SecurityUtils.getUserId() == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String original = file.getOriginalFilename();
        String extension = "";
        if (original != null && original.contains(".")) {
            extension = original.substring(original.lastIndexOf('.'));
        }
        String storedName = UUID.randomUUID() + extension;
        String datePath = LocalDate.now().toString().replace("-", "/");
        Path dir = Paths.get(properties.getUpload().getDir(), datePath);
        Files.createDirectories(dir);
        Path target = dir.resolve(storedName);
        file.transferTo(target);
        String url = "/media/" + datePath + "/" + storedName;

        BlogFile entity = new BlogFile();
        entity.setOriginalName(original == null ? storedName : original);
        entity.setStoredName(storedName);
        entity.setPath(datePath + "/" + storedName);
        entity.setContentType(file.getContentType());
        entity.setSize(file.getSize());
        entity.setUploaderId(SecurityUtils.getUserId());
        entity.setVisibility("public");
        fileMapper.insert(entity);
        return ApiResponse.ok(Map.of("url", url, "name", entity.getOriginalName()));
    }

    @GetMapping("/{id}")
    public ApiResponse<BlogFile> get(@PathVariable Long id) {
        return ApiResponse.ok(fileMapper.findById(id));
    }
}

