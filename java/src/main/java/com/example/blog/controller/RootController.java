package com.example.blog.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 对应 FastAPI 版 main.py 的 @app.get("/") 健康检查
@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, Object> health() {
        return Map.of(
                "status", "ok",
                "message", "迷你博客 API 运行中",
                "docs", "/swagger-ui.html"
        );
    }
}
