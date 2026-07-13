# schemas.py
# 对应 Java: DTO 类 + Bean Validation 注解 (@NotNull @Size 等) + @Valid
from datetime import datetime
from pydantic import BaseModel, ConfigDict


# 创建入参,对应 Java: @Data class PostCreateDTO { @NotNull String title; ... }
class PostCreate(BaseModel):
    title: str
    content: str
    author: str | None = None
    published: bool = True


# 更新入参,全部字段可选,对应 Java: 可选的 PUT/PATCH DTO
class PostUpdate(BaseModel):
    title: str | None = None
    content: str | None = None
    author: str | None = None
    published: bool | None = None


# 出参,统一响应结构,对应 Java: PostResponseDTO
class PostOut(BaseModel):
    # from_attributes=True: 允许直接从 ORM 对象读取属性(旧版 ORM mode),
    # 对应 Java 中用 MapStruct / 手动映射 Entity -> DTO
    model_config = ConfigDict(from_attributes=True)

    id: int
    title: str
    content: str
    author: str | None = None
    published: bool
    created_at: datetime
    updated_at: datetime
