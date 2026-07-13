package com.example.blog.repository;

import com.example.blog.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 对应 FastAPI 版 db.py 的 SessionLocal 底层 + crud.py 的查询逻辑
public interface PostRepository extends JpaRepository<Post, Long> {

    // 关键字 q 为空时返回全部；否则按标题或正文模糊匹配（MySQL 默认不区分大小写，等价于 Python 的 ilike）
    // 按创建时间倒序，对应 crud.py 的 order_by(Post.created_at.desc())
    @Query("SELECT p FROM Post p WHERE (:q IS NULL OR p.title LIKE %:q% OR p.content LIKE %:q%) ORDER BY p.createdAt DESC")
    Page<Post> search(@Param("q") String q, Pageable pageable);
}
