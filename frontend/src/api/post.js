import axios from 'axios'
import { ElMessage } from 'element-plus'

// axios 实例,统一 baseURL 与超时
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://127.0.0.1:8000',
  timeout: 10000,
})

// 响应拦截:集中错误提示,避免每个组件重复处理
api.interceptors.response.use(
  (res) => res,
  (err) => {
    const msg = err.response?.data?.detail || err.message || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(err)
  }
)

// 列表(分页 + 关键字搜索)
export function listPosts(params) {
  return api.get('/posts', { params }).then((r) => r.data)
}
// 详情
export function getPost(id) {
  return api.get(`/posts/${id}`).then((r) => r.data)
}
// 新增
export function createPost(data) {
  return api.post('/posts', data).then((r) => r.data)
}
// 更新
export function updatePost(id, data) {
  return api.put(`/posts/${id}`, data).then((r) => r.data)
}
// 删除
export function removePost(id) {
  return api.delete(`/posts/${id}`).then((r) => r.data)
}
