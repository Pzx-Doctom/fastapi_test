# db.py
# 对应 Java: DataSource / JPA 配置 (Spring Boot application.yml 中的 datasource + EntityManagerFactory)
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, DeclarativeBase

# SQLite 文件型数据库,零配置,适合练手与后续 Java 迁移对照
SQLALCHEMY_DATABASE_URL = "sqlite:///./blog.db"

# connect_args 仅 SQLite 需要:允许在多线程(如 FastAPI 异步线程池)中复用连接
engine = create_engine(
    SQLALCHEMY_DATABASE_URL,
    connect_args={"check_same_thread": False},
)

# SessionLocal: 数据库会话工厂,对应 Java 的 EntityManager / JpaRepository 底层连接
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)


# DeclarativeBase: 所有 ORM 模型的基类,对应 Java 的被 @Entity 标注的类
class Base(DeclarativeBase):
    pass


# get_db: 依赖注入函数,对应 Java 中 @Autowired 注入的 Repository / EntityManager。
# 使用 yield 保证请求结束后自动关闭会话(对应 Java 的 @Transactional 生命周期)。
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
