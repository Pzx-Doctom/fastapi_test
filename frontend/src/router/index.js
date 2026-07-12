import { createRouter, createWebHistory } from 'vue-router'
import PostList from '../views/PostList.vue'
import PostDetail from '../views/PostDetail.vue'
import PostManage from '../views/PostManage.vue'

const routes = [
  { path: '/', name: 'list', component: PostList, meta: { title: '首页' } },
  { path: '/post/:id', name: 'detail', component: PostDetail, props: true, meta: { title: '文章详情' } },
  { path: '/manage', name: 'manage', component: PostManage, meta: { title: '文章管理' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
