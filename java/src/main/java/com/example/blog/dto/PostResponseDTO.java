package com.example.blog.dto;

import lombok.Data;

import java.time.LocalDateTime;

// 对应 FastAPI 版 schemas.py 的 PostOut（统一出参结构）
// 字段命名经 JacksonConfig 全局 snake_case 序列化（createdAt -> created_at）
@Data
public class PostResponseDTO {

    private Long id;
    private String title;
    private String content;
    private String author;
    private Boolean published;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
