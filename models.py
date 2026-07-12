# models.py
# 对应 Java: @Entity 实体类 (JPA 的 @Entity / @Table / @Column)
from datetime import datetime
from sqlalchemy import Integer, String, Text, Boolean, DateTime, func
from sqlalchemy.orm import Mapped, mapped_column
from db import Base


class Post(Base):
    __tablename__ = "posts"

    # 主键自增,对应 Java: @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)

    # 标题,非空,对应 Java: @Column(nullable = false)
    title: Mapped[str] = mapped_column(String(200), nullable=False)

    # 正文,对应 Java: @Column(columnDefinition = "TEXT", nullable = false)
    content: Mapped[str] = mapped_column(Text, nullable=False)

    # 作者,可空,对应 Java: @Column(nullable = true)
    author: Mapped[str | None] = mapped_column(String(100), nullable=True)

    # 是否发布,对应 Java: @Column(nullable = false)
    published: Mapped[bool] = mapped_column(Boolean, default=True)

    # 创建时间,服务端生成,对应 Java: @CreationTimestamp
    created_at: Mapped[datetime] = mapped_column(DateTime, server_default=func.now())

    # 更新时间,更新时刷新,对应 Java: @UpdateTimestamp
    updated_at: Mapped[datetime] = mapped_column(
        DateTime, server_default=func.now(), onupdate=func.now()
    )
