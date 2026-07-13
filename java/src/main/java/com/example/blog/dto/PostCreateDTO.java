package com.example.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// 对应 FastAPI 版 schemas.py 的 PostCreate
@Data
public class PostCreateDTO {

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    private String content;

    @Size(max = 100)
    private String author;

    private Boolean published = true;
}
