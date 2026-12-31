package com.blog.common;

public record PageResult<T>(java.util.List<T> records, long total, int page, int size) {
}
