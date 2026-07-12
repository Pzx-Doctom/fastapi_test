# crud.py
# 对应 Java: Repository / Service 层 (Spring Data JPA 的 JpaRepository + @Service)
from sqlalchemy import or_
from sqlalchemy.orm import Session
from models import Post
from schemas import PostCreate, PostUpdate


# 列表查询:分页(skip/limit)+ 关键字搜索(q 模糊匹配 title 或 content)
def get_posts(db: Session, skip: int = 0, limit: int = 10, q: str | None = None):
    query = db.query(Post)
    if q:
        # 对应 Java: WHERE title LIKE %q% OR content LIKE %q%
        like = f"%{q}%"
        query = query.filter(or_(Post.title.ilike(like), Post.content.ilike(like)))
    # 按创建时间倒序,对应 Java: ORDER BY created_at DESC
    return query.order_by(Post.created_at.desc()).offset(skip).limit(limit).all()


def get_post(db: Session, post_id: int):
    return db.query(Post).filter(Post.id == post_id).first()


def create_post(db: Session, post: PostCreate):
    db_post = Post(
        title=post.title,
        content=post.content,
        author=post.author,
        published=post.published,
    )
    db.add(db_post)
    db.commit()
    db.refresh(db_post)  # 取回数据库生成的 id / 时间,对应 Java 的 @GeneratedValue 回写
    return db_post


def update_post(db: Session, post_id: int, post: PostUpdate):
    db_post = get_post(db, post_id)
    if db_post is None:
        return None
    # 仅更新传入的非空字段,对应 Java 的 BeanUtils.copyProperties 或手动 setter
    update_data = post.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(db_post, key, value)
    db.commit()
    db.refresh(db_post)
    return db_post


def delete_post(db: Session, post_id: int):
    db_post = get_post(db, post_id)
    if db_post is None:
        return None
    db.delete(db_post)
    db.commit()
    return db_post
