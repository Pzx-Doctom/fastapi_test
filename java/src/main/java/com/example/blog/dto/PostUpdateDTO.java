package com.example.blog.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

// 对应 FastAPI 版 schemas.py 的 PostUpdate（全部字段可选，仅更新传入字段）
@Data
public class PostUpdateDTO {

    @Size(max = 200)
    private String title;

    private String content;

    @Size(max = 100)
    private String author;

    private Boolean published;
}
