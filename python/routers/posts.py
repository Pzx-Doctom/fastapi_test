# routers/posts.py
# 对应 Java: @RestController + @RequestMapping("/posts")
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from db import get_db
from schemas import PostCreate, PostUpdate, PostOut
import crud

# prefix 让所有路由都以 /posts 开头,对应 Java 的 @RequestMapping("/posts")
# tags 用于分组展示在 Swagger 文档中
router = APIRouter(prefix="/posts", tags=["posts"])


# 对应 Java: @PostMapping  -> 创建文章
@router.post("/", response_model=PostOut, status_code=201)
def create_post(post: PostCreate, db: Session = Depends(get_db)):
    return crud.create_post(db, post)


# 对应 Java: @GetMapping  -> 列表(分页 + 搜索)
@router.get("/", response_model=list[PostOut])
def list_posts(
    skip: int = Query(0, ge=0, description="跳过的条数"),
    limit: int = Query(10, ge=1, le=100, description="返回的最大条数(上限 100)"),
    q: str | None = Query(None, description="关键字,模糊匹配标题或正文"),
    db: Session = Depends(get_db),
):
    return crud.get_posts(db, skip=skip, limit=limit, q=q)


# 对应 Java: @GetMapping("/{id}")  -> 详情
@router.get("/{post_id}", response_model=PostOut)
def read_post(post_id: int, db: Session = Depends(get_db)):
    db_post = crud.get_post(db, post_id)
    if db_post is None:
        # 对应 Java 全局异常处理抛出的 404
        raise HTTPException(status_code=404, detail="文章不存在")
    return db_post


# 对应 Java: @PutMapping("/{id}")  -> 更新
@router.put("/{post_id}", response_model=PostOut)
def update(post_id: int, post: PostUpdate, db: Session = Depends(get_db)):
    db_post = crud.update_post(db, post_id, post)
    if db_post is None:
        raise HTTPException(status_code=404, detail="文章不存在")
    return db_post


# 对应 Java: @DeleteMapping("/{id}")  -> 删除
@router.delete("/{post_id}")
def delete(post_id: int, db: Session = Depends(get_db)):
    db_post = crud.delete_post(db, post_id)
    if db_post is None:
        raise HTTPException(status_code=404, detail="文章不存在")
    return {"detail": "删除成功", "id": post_id}
