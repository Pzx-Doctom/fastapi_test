# 迷你博客 API（FastAPI 版 / Python）

本目录是项目的 **Python 原始实现**，使用 FastAPI + SQLAlchemy + SQLite。
它与同级 `java/`（Spring Boot 版）提供**完全一致**的 REST 接口，并共用仓库根目录的 `frontend/`。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端框架 | FastAPI |
| 持久层 | SQLAlchemy (ORM) |
| 数据库 | SQLite（`blog.db`，文件即数据库） |
| 数据校验 | Pydantic |
| 服务器 | Uvicorn |

## 目录结构

```
python/
├── main.py          # 应用入口、CORS、建表、路由挂载、健康检查 /
├── db.py            # SQLAlchemy engine / SessionLocal / get_db
├── models.py        # Post 实体（对应 Java 的 @Entity）
├── schemas.py       # Pydantic DTO（对应 Java 的 DTO + 校验）
├── crud.py          # CRUD 逻辑（对应 Java 的 PostService）
├── routers/
│   └── posts.py     # /posts 路由（对应 Java 的 PostController）
├── requirements.txt # 依赖
└── blog.db          # SQLite 数据文件（首次运行自动创建）
```

## 启动步骤

### 1. 安装依赖

```bash
cd python
pip install -r requirements.txt
```

### 2. 启动后端

```bash
uvicorn main:app --reload
```

- 接口基地址：`http://127.0.0.1:8000`
- 健康检查：`http://127.0.0.1:8000/`
- 交互式文档（Swagger）：`http://127.0.0.1:8000/docs`
- 数据库为 SQLite，无需额外安装，表在启动时由 `Base.metadata.create_all` 自动创建。

### 3. 启动前端（可选）

```bash
cd ../frontend
npm install
npm run dev
```

前端默认 `http://localhost:5173`，API 基地址默认 `http://127.0.0.1:8000`，
正好命中本后端（与 `java/` 端口相同）。想切换到 Java 后端，停掉本服务、启动 `java/` 即可。
