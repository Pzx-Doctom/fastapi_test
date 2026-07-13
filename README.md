# 迷你博客 API（单仓库 · 多后端实现）

同一个「迷你博客」项目的 **两种后端实现**，共用一套 Vue 前端：

```
fastapi_test/
├── frontend/   # Vue3 + Vite 前端（python/ 与 java/ 共用）
├── python/     # FastAPI + SQLAlchemy + SQLite 实现
└── java/       # Spring Boot + JPA + MySQL 实现
```

| 后端 | 端口 | 技术栈 | 说明 |
| --- | --- | --- | --- |
| `python/` | 8000 | FastAPI + SQLite | 原始练手版，详见 `python/README.md` |
| `java/` | 8000 | Spring Boot + MySQL | 迁移版，详见 `java/README.md` |

二者接口契约完全一致（`POST/GET/PUT/DELETE /posts`、分页 `skip/limit`、搜索 `q`），
前端默认连接 `http://127.0.0.1:8000`，启动哪个后端就连哪个，无需改前端代码。
