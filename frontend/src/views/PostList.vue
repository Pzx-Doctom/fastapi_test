<template>
  <div class="page-container">
    <section class="list-hero">
      <h1 class="hero-title">最新文章</h1>
      <p class="hero-sub">记录想法，分享世界</p>
      <el-input
        v-model="keyword"
        class="search-box"
        placeholder="搜索标题或正文..."
        :prefix-icon="Search"
        clearable
      />
    </section>

    <div v-loading="loading" class="card-grid">
      <el-empty v-if="!loading && posts.length === 0" description="暂无文章">
        <el-button type="primary" @click="goManage">去发布一篇</el-button>
      </el-empty>

      <el-card
        v-for="post in posts"
        :key="post.id"
        class="post-card"
        shadow="hover"
        @click="openDetail(post.id)"
      >
        <div class="card-top">
          <el-tag v-if="post.published" type="success" size="small" effect="light">已发布</el-tag>
          <el-tag v-else type="info" size="small" effect="light">草稿</el-tag>
          <span class="card-date">{{ formatDate(post.created_at) }}</span>
        </div>
        <h2 class="card-title">{{ post.title }}</h2>
        <p class="card-author"><el-icon><User /></el-icon>{{ post.author || '匿名' }}</p>
        <p class="card-summary">{{ summary(post.content) }}</p>
        <div class="card-foot">
          <span class="read-more">阅读全文 →</span>
        </div>
      </el-card>
    </div>

    <div v-if="total > 0" class="pager">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePage"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search, User } from '@element-plus/icons-vue'
import { listPosts } from '../api/post'

const router = useRouter()
const posts = ref([])
const total = ref(0)
const loading = ref(false)
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(9)

function fetchList() {
  loading.value = true
  // 多请求 1 条用于判断是否存在下一页(后端列表仅返回数组,无 total)
  const limit = pageSize.value + 1
  const skip = (currentPage.value - 1) * pageSize.value
  listPosts({ skip, limit, q: keyword.value || undefined })
    .then((data) => {
      const got = data.length
      posts.value = data.slice(0, pageSize.value)
      total.value = got > pageSize.value ? skip + pageSize.value + 1 : skip + got
    })
    .finally(() => {
      loading.value = false
    })
}

let debounceTimer = null
watch(keyword, () => {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    currentPage.value = 1
    fetchList()
  }, 300)
})

function handlePage(page) {
  currentPage.value = page
  fetchList()
}

function openDetail(id) {
  router.push(`/post/${id}`)
}
function goManage() {
  router.push('/manage')
}

function formatDate(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}
function summary(text) {
  if (!text) return ''
  return text.length > 80 ? text.slice(0, 80) + '…' : text
}

onMounted(fetchList)
</script>

<style scoped>
.list-hero {
  text-align: center;
  padding: 24px 0 36px;
  background: linear-gradient(135deg, #eff6ff 0%, #eef2ff 100%);
  border-radius: 16px;
  margin-bottom: 28px;
}
.hero-title {
  margin: 0 0 8px; font-size: 32px; font-weight: 700;
  background: linear-gradient(90deg, #2563eb, #7c3aed);
  -webkit-background-clip: text; background-clip: text; color: transparent;
}
.hero-sub { margin: 0 0 22px; color: #606266; font-size: 15px; }
.search-box { max-width: 480px; margin: 0 auto; }
.search-box :deep(.el-input__wrapper) { border-radius: 999px; box-shadow: 0 2px 12px rgba(37, 99, 235, 0.12); }

.card-grid {
  display: grid; gap: 20px; min-height: 120px;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
}
.post-card { border-radius: 14px; cursor: pointer; transition: transform 0.2s ease, box-shadow 0.2s ease; border: none; }
.post-card:hover { transform: translateY(-4px); }
.card-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.card-date { color: #909399; font-size: 12px; }
.card-title { margin: 0 0 8px; font-size: 18px; font-weight: 600; color: #303133; }
.card-author { display: flex; align-items: center; gap: 4px; margin: 0 0 10px; color: #606266; font-size: 13px; }
.card-summary { margin: 0 0 14px; color: #606266; font-size: 14px; line-height: 1.6; min-height: 44px; }
.card-foot { text-align: right; }
.read-more { color: #409eff; font-size: 13px; font-weight: 500; }

.pager { display: flex; justify-content: center; margin-top: 32px; }
</style>
