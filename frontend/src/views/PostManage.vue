<template>
  <div class="page-container">
    <div class="manage-head">
      <div>
        <h1 class="manage-title">文章管理</h1>
        <p class="manage-sub">共 {{ posts.length }} 篇文章</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增文章</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="posts" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="220">
          <template #default="{ row }">
            <span class="cell-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="140">
          <template #default="{ row }">
            <span class="cell-author"><el-icon><User /></el-icon>{{ row.author || '匿名' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="published" label="状态" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.published" type="success" size="small" effect="light">已发布</el-tag>
            <el-tag v-else type="info" size="small" effect="light">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDate(row.created_at) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" :icon="Delete" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <span>还没有文章,点击右上角“新增文章”开始创作吧</span>
        </template>
      </el-table>
    </el-card>

    <PostFormDialog
      ref="dialogRef"
      v-model="dialogVisible"
      :mode="dialogMode"
      :post="editingPost"
      @saved="onSaved"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Edit, Delete, Plus } from '@element-plus/icons-vue'
import { listPosts, createPost, updatePost, removePost } from '../api/post'
import PostFormDialog from '../components/PostFormDialog.vue'

const posts = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogMode = ref('create')
const editingPost = ref(null)
const dialogRef = ref(null)

function fetchAll() {
  loading.value = true
  listPosts({ skip: 0, limit: 100 })
    .then((data) => {
      posts.value = data
    })
    .finally(() => {
      loading.value = false
    })
}

function openCreate() {
  dialogMode.value = 'create'
  editingPost.value = null
  dialogVisible.value = true
}
function openEdit(post) {
  dialogMode.value = 'edit'
  editingPost.value = post
  dialogVisible.value = true
}

async function onSaved(payload) {
  try {
    if (dialogMode.value === 'edit' && editingPost.value) {
      await updatePost(editingPost.value.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createPost(payload)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    fetchAll()
  } catch (e) {
    // 错误提示已由 axios 拦截器统一处理
  } finally {
    dialogRef.value?.stopSubmitting()
  }
}

function onDelete(post) {
  ElMessageBox.confirm(`确定删除《${post.title}》吗？此操作不可恢复。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    confirmButtonClass: 'el-button--danger',
  })
    .then(async () => {
      await removePost(post.id)
      ElMessage.success('删除成功')
      fetchAll()
    })
    .catch(() => {})
}

function formatDate(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

onMounted(fetchAll)
</script>

<style scoped>
.manage-head {
  display: flex; align-items: flex-end; justify-content: space-between;
  margin-bottom: 22px;
}
.manage-title { margin: 0 0 6px; font-size: 26px; font-weight: 700; color: #1f2937; }
.manage-sub { margin: 0; color: #909399; font-size: 14px; }
.table-card { border-radius: 14px; border: none; }
.cell-title { font-weight: 500; color: #303133; }
.cell-author { display: flex; align-items: center; gap: 4px; color: #606266; }
</style>
