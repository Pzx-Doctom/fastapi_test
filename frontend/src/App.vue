<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="header-inner">
        <div class="brand" @click="goHome">
          <el-icon class="brand-icon"><Notebook /></el-icon>
          <span class="brand-text">迷你博客</span>
        </div>
        <el-menu
          :default-active="activeIndex"
          mode="horizontal"
          :router="true"
          class="app-menu"
          text-color="#cbd5e1"
          active-text-color="#ffffff"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/manage">文章管理</el-menu-item>
        </el-menu>
      </div>
    </header>

    <main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="app-footer">© 2026 迷你博客 · 基于 Vue 3 + Element Plus 构建</footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

// 详情页也高亮“首页”
const activeIndex = computed(() => (route.path.startsWith('/post') ? '/' : route.path))
function goHome() {
  router.push('/')
}
</script>

<style>
/* ===== 全局基础样式 ===== */
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; }
body {
  font-family: 'PingFang SC', 'Microsoft YaHei', system-ui, -apple-system, sans-serif;
  color: #303133;
  background: #f5f7fa;
}
.page-container { max-width: 1100px; margin: 0 auto; padding: 32px 20px 48px; }
a { text-decoration: none; color: inherit; }

/* ===== 应用外壳 ===== */
.app-shell { min-height: 100vh; display: flex; flex-direction: column; }

.app-header {
  position: fixed; top: 0; left: 0; right: 0; height: 64px; z-index: 100;
  background: linear-gradient(135deg, #1e293b 0%, #334155 55%, #2563eb 160%);
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.18);
}
.header-inner {
  max-width: 1100px; margin: 0 auto; height: 64px; padding: 0 20px;
  display: flex; align-items: center; gap: 32px;
}
.brand { display: flex; align-items: center; gap: 8px; cursor: pointer; color: #fff; }
.brand-icon { font-size: 24px; color: #60a5fa; }
.brand-text { font-size: 20px; font-weight: 700; letter-spacing: 1px; }

.app-menu { flex: 1; border-bottom: none; background: transparent; }
.app-menu.el-menu--horizontal > .el-menu-item {
  height: 64px; line-height: 64px; font-size: 15px; border-bottom: 2px solid transparent;
}
.app-menu.el-menu--horizontal > .el-menu-item.is-active {
  border-bottom: 2px solid #60a5fa; font-weight: 600; background: transparent;
}

.app-main { flex: 1; padding-top: 64px; }
.app-footer { text-align: center; color: #909399; font-size: 13px; padding: 24px 0 28px; }

/* 路由切换淡入淡出 */
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease, transform 0.2s ease; }
.fade-enter-from { opacity: 0; transform: translateY(8px); }
.fade-leave-to { opacity: 0; }
</style>
