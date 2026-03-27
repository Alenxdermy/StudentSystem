<template>
  <div class="common-layout">
    <el-container>
      <el-header class="header">
        <div class="logo">学生管理系统</div>
        <div class="user-info">
          <span>欢迎你, {{ username }}</span>
          <el-button type="text" @click="logout" style="margin-left: 10px; color: #fff">退出登录</el-button>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu
            default-active="/home"
            router
            class="el-menu-vertical-demo"
          >
            <el-menu-item index="/home">
              <el-icon><user-filled /></el-icon>
              <span>学生管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const username = ref('')

onMounted(() => {
  console.log('Layout component mounted')
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    username.value = user.nickname || user.username
  }
})

const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.header {
  background-color: #409eff;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo {
  font-size: 20px;
  font-weight: bold;
}
.el-aside {
  height: calc(100vh - 60px);
  border-right: 1px solid #eee;
}
</style>
