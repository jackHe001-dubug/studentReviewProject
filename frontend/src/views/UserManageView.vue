<template>
  <el-card>
    <div class="toolbar">
      <h3>用户管理</h3>
      <el-button @click="loadUsers" :loading="loading">刷新</el-button>
    </div>
    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" width="120">
        <template #default="{ row }">
          {{ row.role === 'ADMIN' ? '管理员' : '学生' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ENABLED' ? 'success' : 'danger'">
            {{ row.status === 'ENABLED' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 'ENABLED'"
            type="danger"
            link
            :disabled="row.id === auth.user?.id"
            @click="changeStatus(row, 'DISABLED')"
          >
            禁用
          </el-button>
          <el-button
            v-else
            type="primary"
            link
            @click="changeStatus(row, 'ENABLED')"
          >
            启用
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="page"
        @current-change="loadUsers"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fetchUsers, updateUserStatus } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const users = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function loadUsers() {
  loading.value = true
  try {
    const res = await fetchUsers({ page: page.value, size: pageSize.value })
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function changeStatus(row, status) {
  const action = status === 'DISABLED' ? '禁用' : '启用'
  await ElMessageBox.confirm(`确认${action}用户 ${row.username}？`, '提示', { type: 'warning' })
  try {
    await updateUserStatus(row.id, status)
    ElMessage.success(`${action}成功`)
    await loadUsers()
  } catch (e) {
    ElMessage.error(e.message || `${action}失败`)
  }
}

onMounted(loadUsers)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

h3 {
  margin: 0;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
