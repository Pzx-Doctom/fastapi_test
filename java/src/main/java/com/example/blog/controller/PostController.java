package com.example.blog.controller;

import com.example.blog.dto.PostCreateDTO;
import com.example.blog.dto.PostResponseDTO;
import com.example.blog.dto.PostUpdateDTO;
import com.example.blog.entity.Post;
import com.example.blog.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

// 对应 FastAPI 版 routers/posts.py 的 APIRouter(prefix="/posts")
@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // 对应 POST /posts，返回 201
    @PostMapping
    public ResponseEntity<PostResponseDTO> createPost(@Valid @RequestBody PostCreateDTO dto) {
        Post post = postService.createPost(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(post));
    }

    // 对应 GET /posts，列表（分页 + 搜索），返回纯数组以兼容前端
    @GetMapping
    public List<PostResponseDTO> listPosts(
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String q) {
        return postService.getPosts(skip, limit, q).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // 对应 GET /posts/{id}，详情
    @GetMapping("/{id}")
    public PostResponseDTO getPost(@PathVariable Long id) {
        return toDto(postService.getPost(id));
    }

    // 对应 PUT /posts/{id}，更新
    @PutMapping("/{id}")
    public PostResponseDTO updatePost(@PathVariable Long id, @Valid @RequestBody PostUpdateDTO dto) {
        return toDto(postService.updatePost(id, dto));
    }

    // 对应 DELETE /posts/{id}，删除
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok(java.util.Map.of("detail", "删除成功", "id", id));
    }

    private PostResponseDTO toDto(Post p) {
        PostResponseDTO dto = new PostResponseDTO();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setContent(p.getContent());
        dto.setAuthor(p.getAuthor());
        dto.setPublished(p.getPublished());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());
        return dto;
    }
}
