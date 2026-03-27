<template>
  <div class="login-container">
      <div class="login-box">
        <div class="title-wrapper">
        <el-icon size="28" color="#409EFF" class="title-icon"><User /></el-icon>
        <h2 class="title">学生管理系统登录</h2>
      </div>

      <el-form
          :model="loginForm"
          :rules="rules"
          ref="loginFormRef"
          label-width="80px"
          class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              show-password
              prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item class="login-btn-group">
             <el-button type="primary" @click="handleLogin" class="login-btn">
            登录
          </el-button>
          <div class="register-link">
            还没有账号？<router-link to="/register">立即注册</router-link>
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
import { User, Lock } from '@element-plus/icons-vue'
import { loginApi } from '../api'

const router = useRouter()
const loginFormRef = ref()

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate()
  try {
    const res: any = await loginApi(loginForm)
    if (res.code === 200) {
      ElMessage.success('登录成功')
      localStorage.setItem('user', JSON.stringify(res.data))
      router.push('/home')
    }
  } catch (err: any) {
    console.error('登录异常:', err)
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 0;
  padding: 0;
}

.login-box {
  width: 420px;
  padding: 45px 40px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  animation: fadeIn 0.6s ease-out;
}

.login-box:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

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

.login-form {
  --el-form-item-margin-bottom: 24px;
}

.login-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  transition: background-color 0.2s;
}

.login-btn-group {
  margin-top: 10px;
  margin-bottom: 0 !important;
}

.register-link {
  margin-top: 15px;
  text-align: center;
  font-size: 14px;
  color: #7f8c8d;
}

.register-link :deep(a) {
  color: #409EFF;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.register-link :deep(a):hover {
  color: #66b1ff;
  text-decoration: underline;
}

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

@media (max-width: 520px) {
  .login-box {
    width: 90%;
    padding: 35px 25px;
  }
  .title {
    font-size: 22px;
  }
}
</style>