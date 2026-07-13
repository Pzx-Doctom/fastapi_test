package com.example.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// 对应 FastAPI 版 models.py 的 Post 类 (@Entity <-> SQLALchemy Mapped)
@Data
@Entity
@Table(name = "posts")
public class Post {

    // 主键自增：对应 @Id @GeneratedValue(strategy = IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 标题，非空，最长 200：对应 String(200), nullable=False
    @Column(nullable = false, length = 200)
    private String title;

    // 正文，非空：对应 Text, nullable=False
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 作者，可空：对应 String(100), nullable=True
    @Column(length = 100)
    private String author;

    // 是否发布，默认 true：对应 Boolean, default=True
    @Column(nullable = false)
    private Boolean published = true;

    // 创建时间，服务端生成：对应 @CreationTimestamp
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // 更新时间，更新时刷新：对应 @UpdateTimestamp
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
