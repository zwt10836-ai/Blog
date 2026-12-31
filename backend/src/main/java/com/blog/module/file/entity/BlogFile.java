package com.blog.module.file.entity;

import java.time.LocalDateTime;

public class BlogFile {
    private Long id;
    private String originalName;
    private String storedName;
    private String path;
    private String contentType;
    private Long size;
    private Long uploaderId;
    private Long articleVersionId;
    private String visibility;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String storedName) { this.storedName = storedName; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
    public Long getUploaderId() { return uploaderId; }
    public void setUploaderId(Long uploaderId) { this.uploaderId = uploaderId; }
    public Long getArticleVersionId() { return articleVersionId; }
    public void setArticleVersionId(Long articleVersionId) { this.articleVersionId = articleVersionId; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
