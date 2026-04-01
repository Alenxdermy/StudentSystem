<template>
  <div class="app-wrapper">
    <!-- 侧边栏 -->
    <el-aside :class="['sidebar-container', isCollapse ? 'collapsed' : '']">
      <div class="logo-container">
        <el-icon size="24" color="#409EFF"><School /></el-icon>
        <span v-show="!isCollapse" class="logo-text">学生管理系统</span>
      </div>
      
      <el-menu
        :default-active="route.path"
        router
        class="el-menu-vertical"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/home">
          <el-icon><UserFilled /></el-icon>
          <template #title>学生管理</template>
        </el-menu-item>
        <!-- 可以在这里添加更多菜单项 -->
      </el-menu>
    </el-aside>

    <!-- 主容器 -->
    <div :class="['main-container', isCollapse ? 'collapsed' : '']">
      <!-- 顶栏 -->
      <el-header class="navbar">
        <div class="left-menu">
          <el-icon class="hamburger" @click="toggleSideBar">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.name === 'Home' ? '学生管理' : '' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="right-menu">
          <el-dropdown trigger="click">
            <div class="avatar-wrapper">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="user-name">{{ nickname || username }}</span>
              <el-icon><CaretBottom /></el-icon>
            </div>
            <template #footer>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  UserFilled, 
  School, 
  Expand, 
  Fold, 
  CaretBottom, 
  SwitchButton 
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const username = ref('')
const nickname = ref('')
const isCollapse = ref(false)

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    username.value = user.username
    nickname.value = user.nickname
  }
})

const toggleSideBar = () => {
  isCollapse.value = !isCollapse.value
}

const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.app-wrapper {
  display: flex;
  height: 100vh;
  width: 100%;
  background-color: #f0f2f5;
}

/* 侧边栏样式 */
.sidebar-container {
  width: 210px;
  height: 100%;
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
  z-index: 1001;
}
.sidebar-container.collapsed {
  width: 64px;
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  background-color: #2b2f3a;
}
.logo-text {
  margin-left: 12px;
  color: #fff;
  font-weight: 600;
  font-size: 16px;
  white-space: nowrap;
}

.el-menu-vertical {
  border: none;
}

/* 主内容容器 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100%;
  transition: margin-left 0.3s;
  overflow-x: hidden;
}

/* 顶栏样式 */
.navbar {
  height: 60px !important;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
}

.left-menu {
  display: flex;
  align-items: center;
}
.hamburger {
  font-size: 20px;
  cursor: pointer;
  margin-right: 15px;
  transition: background .3s;
}
.hamburger:hover {
  background: rgba(0, 0, 0, .025);
}

.right-menu {
  display: flex;
  align-items: center;
}
.avatar-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-name {
  margin: 0 8px;
  font-size: 14px;
  color: #606266;
}

.app-main {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

/* 动画效果 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all .3s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
