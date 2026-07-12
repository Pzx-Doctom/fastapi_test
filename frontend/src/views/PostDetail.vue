<template>
  <div class="page-container detail-container" v-loading="loading">
    <el-page-header class="detail-back" @back="goBack">
      <template #content><span class="back-text">返回列表</span></template>
    </el-page-header>

    <template v-if="post">
      <h1 class="detail-title">{{ post.title }}</h1>
      <div class="detail-meta">
        <span class="meta-item"><el-icon><User /></el-icon>{{ post.author || '匿名' }}</span>
        <span class="meta-item"><el-icon><Clock /></el-icon>发布于 {{ formatDate(post.created_at) }}</span>
        <el-tag v-if="post.published" type="success" size="small" effect="light">已发布</el-tag>
        <el-tag v-else type="info" size="small" effect="light">草稿</el-tag>
      </div>
      <el-divider />
      <article class="detail-content">{{ post.content }}</article>

      <div class="detail-actions">
        <el-button @click="goBack">← 返回列表</el-button>
        <el-button type="primary" @click="goEdit">编辑文章</el-button>
      </div>
    </template>

    <el-empty v-else-if="!loading" description="文章不存在或已删除">
      <el-button type="primary" @click="goBack">回到列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, Clock } from '@element-plus/icons-vue'
import { getPost } from '../api/post'

const route = useRoute()
const router = useRouter()
const post = ref(null)
const loading = ref(false)

function fetchDetail(id) {
  loading.value = true
  post.value = null
  getPost(id)
    .then((data) => {
      post.value = data
    })
    .catch(() => {
      // 错误提示已由拦截器统一处理,此处回到列表
      setTimeout(() => router.replace('/'), 1200)
    })
    .finally(() => {
      loading.value = false
    })
}

function formatDate(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}
function goBack() {
  router.push('/')
}
function goEdit() {
  router.push('/manage')
}

onMounted(() => fetchDetail(route.params.id))
// 在同一路由内切换不同文章 id 时重新拉取
watch(() => route.params.id, (id) => { if (id) fetchDetail(id) })
</script>

<style scoped>
.detail-container { max-width: 820px; }
.detail-back { margin-bottom: 20px; }
.back-text { font-size: 14px; color: #606266; }
.detail-title { margin: 0 0 16px; font-size: 30px; font-weight: 700; line-height: 1.4; color: #1f2937; }
.detail-meta { display: flex; align-items: center; gap: 18px; color: #909399; font-size: 14px; }
.meta-item { display: flex; align-items: center; gap: 4px; }
.detail-content {
  white-space: pre-wrap; word-break: break-word; line-height: 1.9;
  font-size: 16px; color: #374151; margin: 8px 0 28px;
}
.detail-actions { display: flex; gap: 12px; }
</style>
