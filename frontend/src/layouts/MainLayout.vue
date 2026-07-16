<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">学情诊断</div>
      <el-menu :default-active="active" router background-color="#111827" text-color="#e5e7eb" active-text-color="#93c5fd">
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item v-if="auth.isAdmin" index="/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="title">{{ pageTitle }}</div>
        <div class="user-area">
          <span>{{ auth.user?.username }}（{{ roleLabel }}）</span>
          <el-button type="primary" link @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const active = computed(() => route.path)
const roleLabel = computed(() => (auth.isAdmin ? '管理员' : '学生'))
const pageTitle = computed(() => {
  if (route.name === 'users') return '用户管理'
  return '首页'
})

function onLogout() {
  auth.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.aside {
  background: #111827;
  color: #fff;
}

.brand {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  border-bottom: 1px solid #1f2937;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.user-area {
  display: flex;
  gap: 12px;
  align-items: center;
  color: #4b5563;
}

.main {
  background: #f3f4f6;
}
</style>
