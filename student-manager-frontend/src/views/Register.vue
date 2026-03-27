<template>
  <div class="register-container">
    <!-- 注册卡片：统一动画、悬浮效果、阴影 -->
    <div class="register-box">
      <!-- 标题区域：图标+文字，和登录页风格统一 -->
      <div class="title-wrapper">
        <el-icon size="28" color="#409EFF" class="title-icon"><Edit /></el-icon>
        <h2 class="title">学生管理系统注册</h2>
      </div>

      <el-form
          :model="registerForm"
          :rules="rules"
          ref="registerFormRef"
          label-width="80px"
          class="register-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              show-password
              prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item label="昵称" prop="nickname">
          <el-input
              v-model="registerForm.nickname"
              placeholder="请输入昵称"
              prefix-icon="UserFilled"
          />
        </el-form-item>

        <el-form-item class="btn-group">
          <!-- 优化注册按钮 -->
          <el-button type="primary" @click="handleRegister" class="register-btn">
            注册
          </el-button>
          <!-- 优化登录链接 -->
          <div class="login-link">
            已有账号？<router-link to="/login">立即登录</router-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
// 引入图标（和登录页统一）
import { User, Lock, UserFilled, Edit } from '@element-plus/icons-vue'
import { registerApi } from '../api'

// 👇 所有业务逻辑、校验、接口请求完全保持不变
const router = useRouter()
const registerFormRef = ref()

const registerForm = reactive({
  username: '',
  password: '',
  nickname: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate()
  try {
    const res: any = await registerApi(registerForm)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    }
  } catch (err: any) {
    console.error('注册异常:', err)
  }
}
</script>

<style scoped>
/* 根容器：和登录页完全一致的渐变背景 */
.register-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 0;
  padding: 0;
}

/* 注册卡片：和登录框样式统一，动画+阴影+悬浮效果 */
.register-box {
  width: 420px;
  padding: 45px 40px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  animation: fadeIn 0.6s ease-out;
}

/* 卡片悬浮上浮效果 */
.register-box:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

/* 标题区域：和登录页统一排版 */
.title-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 35px;
}

.title {
  margin: 0;
  font-size: 26px;
  font-weight: 600;
  color: #2c3e50;
  letter-spacing: 1px;
}

/* 表单间距优化 */
.register-form {
  --el-form-item-margin-bottom: 24px;
}

/* 注册按钮样式 */
.register-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  transition: background-color 0.2s;
}

/* 按钮组和链接样式 */
.btn-group {
  margin-top: 10px;
  margin-bottom: 0 !important;
}

.login-link {
  margin-top: 15px;
  text-align: center;
  font-size: 14px;
  color: #7f8c8d;
}

.login-link :deep(a) {
  color: #409EFF;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.login-link :deep(a):hover {
  color: #66b1ff;
  text-decoration: underline;
}

/* 淡入入场动画（和登录页一致） */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式适配：手机端自动调整 */
@media (max-width: 520px) {
  .register-box {
    width: 90%;
    padding: 35px 25px;
  }
  .title {
    font-size: 22px;
  }
}
</style>