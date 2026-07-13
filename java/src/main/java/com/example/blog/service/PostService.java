package com.example.blog.service;

import com.example.blog.dto.PostCreateDTO;
import com.example.blog.dto.PostUpdateDTO;
import com.example.blog.entity.Post;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 对应 FastAPI 版 crud.py 的业务逻辑
@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // 列表：分页(skip/limit) + 关键字搜索，按创建时间倒序
    public Page<Post> getPosts(int skip, int limit, String q) {
        Pageable pageable = PageRequest.of(skip / limit, limit);
        return postRepository.search(q, pageable);
    }

    // 详情：不存在则抛 404
    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("文章不存在"));
    }

    // 创建
    @Transactional
    public Post createPost(PostCreateDTO dto) {
        Post post = new Post();
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setAuthor(dto.getAuthor());
        post.setPublished(dto.getPublished() != null ? dto.getPublished() : true);
        return postRepository.save(post);
    }

    // 更新：仅覆盖传入的非空字段（对应 Python 的 model_dump(exclude_unset=True)）
    @Transactional
    public Post updatePost(Long id, PostUpdateDTO dto) {
        Post post = getPost(id);
        if (dto.getTitle() != null) post.setTitle(dto.getTitle());
        if (dto.getContent() != null) post.setContent(dto.getContent());
        if (dto.getAuthor() != null) post.setAuthor(dto.getAuthor());
        if (dto.getPublished() != null) post.setPublished(dto.getPublished());
        return postRepository.save(post);
    }

    // 删除：不存在则抛 404
    @Transactional
    public void deletePost(Long id) {
        Post post = getPost(id);
        postRepository.delete(post);
    }
}
