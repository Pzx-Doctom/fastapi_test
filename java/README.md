# 迷你博客 API（Spring Boot 版）

本项目是 `fastapi_test`（FastAPI + SQLite 迷你博客）的 **Java 迁移版本**，使用 Spring Boot 3 + Maven + MySQL，
并**复用同一仓库内原有的 Vue3 + Vite 前端**（`../frontend`）。后端接口与 FastAPI 版保持**完全一致**
（路径、参数、状态码、响应结构），前端业务代码无需修改。

> 本目录 `java/` 是 Maven 工程，与仓库根目录的 Python 版（`main.py` 等）并列共存。
> 二者共用 `frontend/`，不会同时运行（后端端口都是 8000，谁先启动前端就连谁）。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 3.3.x + Java 17 |
| 持久层 | Spring Data JPA + Hibernate |
| 数据库 | MySQL 8.x（Connector/J 8） |
| 参数校验 | spring-boot-starter-validation（Jakarta Bean Validation） |
| API 文档 | springdoc-openapi（Swagger UI：`/swagger-ui.html`） |
| 构建 | Maven |
| 前端 | Vue3 + Vite + ElementPlus + axios（复用仓库根目录 `frontend/`） |

## 目录结构

```
fastapi_test/
├── frontend/                          # Vue 前端，python/ 与 java/ 共用
├── python/                            # FastAPI 版后端（详见 python/README.md）
│   ├── main.py / db.py / models.py ...
│   └── routers/
└── java/                              # 本 Spring Boot 工程
    ├── pom.xml                        # Maven 依赖与构建配置
    ├── README.md
    └── src/main/
        ├── java/com/example/blog/
        │   ├── BlogApplication.java       # 启动类
        │   ├── config/                    # CORS、Jackson(snake_case) 配置
        │   ├── entity/Post.java           # JPA 实体（对应 models.py）
        │   ├── repository/PostRepository  # 分页 + 关键字模糊搜索
        │   ├── dto/                       # PostCreateDTO / PostUpdateDTO / PostResponseDTO
        │   ├── service/PostService        # 业务逻辑（对应 crud.py）
        │   ├── controller/                # PostController、RootController
        │   └── exception/                 # 404 全局异常处理
        └── resources/application.yml      # 数据源、JPA、端口、springdoc 配置
```

## 接口一览（与 FastAPI 版一一对应）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/` | 健康检查，返回 `{status, message, docs}` |
| POST | `/posts` | 创建文章，返回 201 + 文章对象 |
| GET | `/posts?skip=0&limit=10&q=` | 列表（分页 + 标题/正文关键字搜索，按创建时间倒序），返回纯数组 |
| GET | `/posts/{id}` | 文章详情，不存在返回 404 |
| PUT | `/posts/{id}` | 更新（仅更新传入字段），不存在返回 404 |
| DELETE | `/posts/{id}` | 删除，返回 `{detail, id}`，不存在返回 404 |

Swagger 文档：`http://127.0.0.1:8000/swagger-ui.html`

## 启动步骤

### 1. 准备 MySQL

创建数据库（库名 `blog`，字符集 utf8mb4）：

```sql
CREATE DATABASE blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库账号密码

`application.yml` 中的账号密码通过环境变量注入，默认 `root` / **空密码**（本机 MySQL 的 root 无密码）。
如不同，可二选一：
- 修改 `src/main/resources/application.yml` 的 `spring.datasource.username/password`；
- 或启动时指定环境变量：`DB_USERNAME=xxx DB_PASSWORD=yyy`。

> 首次运行前请先建库（字符集 utf8mb4）：
> ```sql
> CREATE DATABASE blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
> ```
> 表结构由 `spring.jpa.hibernate.ddl-auto: update` 在首次启动时自动创建（仅开发用）。

### 3. 启动后端（Spring Boot）

> ⚠️ 本机装的 Maven 是 32 位、且默认 `java` 指向 JDK 8。直接用 `mvn spring-boot:run`
> 会被 WOW64 把 JDK 17 路径重定向到空目录，从而误用 JDK 8 编译而失败。
> 因此请用仓库内的启动脚本 `java/run.bat`：它用 64 位 JDK 17 的 `java` 直接拉起
> Maven 启动器（`org.codehaus.classworlds.Launcher`），绕开该坑。

```bash
# 在项目根目录执行（脚本内含 JDK17 路径与 Maven 启动器，日志写到 java/.mvn.log）
java\run.bat
```

后端就绪后访问 `http://127.0.0.1:8000/` 应返回健康检查信息。
（如需打包部署：`mvn clean package -DskipTests` 后，用 64 位 JDK 17 运行 `java -jar target/spring-blog-1.0.0.jar`）

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认 `http://localhost:5173`，API 基地址默认 `http://127.0.0.1:8000`，
正好命中本 Java 后端（与 Python 版端口相同），**无需任何 env 配置、无需代理**
（后端已放开 CORS）。想切回 Python 后端，停掉 Java、在 `python/` 目录运行
`uvicorn main:app --reload` 即可。

## 与 FastAPI 版的主要差异

- 数据库由 SQLite 改为 MySQL（本版选择）。
- 字段命名：Java 实体用 camelCase，经 Jackson 全局 `snake_case` 序列化后，
  对外 JSON 仍为 `created_at` / `updated_at`，与前端完全兼容。
- 自动建表由 `Base.metadata.create_all` 改为 JPA `ddl-auto: update`。
- 文档由 `/docs` 改为 Springdoc 的 `/swagger-ui.html`。
- 后端端口统一为 `8000`，与 Python 版一致，便于前端零配置切换。
