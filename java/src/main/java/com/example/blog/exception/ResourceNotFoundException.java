package com.example.blog.exception;

// 资源不存在异常：对应 FastAPI 版 raise HTTPException(status_code=404, detail="文章不存在")
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
