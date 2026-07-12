# main.py
# 对应 Java: Spring Boot 启动类 (@SpringBootApplication) + 路由注册
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from db import engine, Base
import routers.posts as posts_router

# 应用入口,对应 Java 的 main() 中 SpringApplication.run(...)
app = FastAPI(title="迷你博客 API", version="1.0.0", description="FastAPI 练手项目,后续将迁移到 Spring Boot")

# CORS 配置,对应 Java 的 @CrossOrigin / WebMvcConfigurer
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

# 启动时建表(练手简化;生产环境应使用 Alembic 数据库迁移)
# 对应 Java: Hibernate 的 ddl-auto=update(仅开发用)
Base.metadata.create_all(bind=engine)

# 挂载路由,对应 Java 中 @RestController 被组件扫描自动注册
app.include_router(posts_router.router)


# 健康检查 / 根路径,对应 Java 的 @GetMapping("/")
@app.get("/", tags=["health"])
def health_check():
    return {"status": "ok", "message": "迷你博客 API 运行中", "docs": "/docs"}
