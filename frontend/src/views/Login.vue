<template>
  <div class="login-container">
    <!-- 背景动画粒子 -->
    <div class="particles">
      <div class="particle" v-for="i in 50" :key="i" :style="getParticleStyle(i)"></div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="login-card animate-fade-in-up">
      <!-- Logo区域 -->
      <div class="logo-section">
        <div class="logo-icon">
          <el-icon :size="48"><IconMenu /></el-icon>
        </div>
        <h1 class="system-title">应急物资智能管理系统</h1>
        <p class="system-subtitle">Emergency Supply Management System</p>
      </div>

      <!-- 登录表单 -->
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名" 
            size="large"
            class="modern-input"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password"
            placeholder="请输入密码" 
            size="large"
            show-password
            class="modern-input"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <button 
            class="gradient-button" 
            :class="{ loading: loading }"
            @click.prevent="handleLogin"
          >
            <span v-if="!loading">登 录</span>
            <span v-else class="loading-spinner"></span>
          </button>
        </el-form-item>
      </el-form>

      <!-- 快速登录 -->
      <div class="demo-section">
        <div class="divider">
          <span>快速体验</span>
        </div>
        <div class="demo-badges">
          <div class="demo-badge" @click="fillAccount('admin')">
            <el-icon><Avatar /></el-icon>
            <span>管理员</span>
          </div>
          <div class="demo-badge" @click="fillAccount('auditor01')">
            <el-icon><Check /></el-icon>
            <span>审批人</span>
          </div>
          <div class="demo-badge" @click="fillAccount('wh01')">
            <el-icon><Box /></el-icon>
            <span>仓管员</span>
          </div>
          <div class="demo-badge" @click="fillAccount('courier01')">
            <el-icon><Van /></el-icon>
            <span>配送员</span>
          </div>
          <div class="demo-badge" @click="fillAccount('requester01')">
            <el-icon><User /></el-icon>
            <span>申领人</span>
          </div>
        </div>
        <p class="demo-hint">点击快速填充账号，密码统一为 123456</p>
      </div>
    </div>

    <!-- 底部信息 -->
    <div class="footer animate-fade-in">
      <p>校园应急物资智能管理系统 v1.0</p>
      <p style="font-size: 12px; margin-top: 5px; opacity: 0.7">© 2026 Emergency Supply Management</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar, Check, Box, Van, Menu as IconMenu } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 生成粒子样式
const getParticleStyle = (index) => {
  const size = Math.random() * 4 + 2
  const left = Math.random() * 100
  const delay = Math.random() * 20
  const duration = Math.random() * 10 + 10
  
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${left}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

const fillAccount = (username) => {
  form.username = username
  form.password = '123456'
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.doLogin(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-primary);
  background-size: 200% 200%;
  animation: gradientShift 15s ease infinite;
  position: relative;
  overflow: hidden;
}

/* 背景粒子 */
.particles {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  animation: float linear infinite;
}

@keyframes float {
  0% {
    transform: translateY(100vh) translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) translateX(100px);
    opacity: 0;
  }
}

/* 登录卡片 */
.login-card {
  width: 480px;
  padding: 48px;
  background: var(--glass-bg-white);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-2xl);
  position: relative;
  z-index: 1;
}

/* Logo区域 */
.logo-section {
  text-align: center;
  margin-bottom: var(--spacing-xl);
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-md);
  background: var(--gradient-primary);
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-primary);
  animation: pulse 2s ease-in-out infinite;
}

.system-title {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: white;
  margin-bottom: var(--spacing-xs);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.system-subtitle {
  font-size: var(--font-size-sm);
  color: rgba(255, 255, 255, 0.9);
  font-weight: var(--font-weight-medium);
  letter-spacing: 1px;
}

/* 表单样式 */
.login-form {
  margin-bottom: var(--spacing-lg);
}

:deep(.modern-input .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border: 2px solid transparent;
  border-radius: var(--radius-lg);
  padding: 12px 16px;
  box-shadow: var(--shadow-md);
  transition: all var(--duration-normal) var(--ease-out);
}

:deep(.modern-input .el-input__wrapper:hover) {
  border-color: var(--color-primary-light);
  box-shadow: var(--shadow-primary);
}

:deep(.modern-input .el-input__wrapper.is-focus) {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-primary);
  background: white;
}

:deep(.modern-input .el-input__prefix) {
  color: var(--color-primary);
}

/* 渐变按钮 */
.gradient-button {
  width: 100%;
  height: 48px;
  background: var(--gradient-primary);
  border: none;
  border-radius: var(--radius-lg);
  color: white;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  box-shadow: var(--shadow-primary);
  transition: all var(--duration-normal) var(--ease-out);
  position: relative;
  overflow: hidden;
}

.gradient-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.gradient-button:hover::before {
  left: 100%;
}

.gradient-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px -5px rgba(102, 126, 234, 0.6);
}

.gradient-button:active {
  transform: translateY(0);
}

.gradient-button.loading {
  opacity: 0.8;
  cursor: not-allowed;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  display: inline-block;
  animation: spin 0.8s linear infinite;
}

/* 快速登录 */
.demo-section {
  text-align: center;
}

.divider {
  display: flex;
  align-items: center;
  margin: var(--spacing-lg) 0;
  color: rgba(255, 255, 255, 0.8);
  font-size: var(--font-size-sm);
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.3);
}

.divider span {
  padding: 0 var(--spacing-md);
}

.demo-badges {
  display: flex;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
  justify-content: center;
  margin-bottom: var(--spacing-md);
}

.demo-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--duration-normal) var(--ease-out);
  box-shadow: var(--shadow-md);
}

.demo-badge:hover {
  background: white;
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
}

.demo-badge .el-icon {
  font-size: 20px;
  color: var(--color-primary);
}

.demo-badge span {
  font-size: 12px;
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
}

.demo-hint {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-top: var(--spacing-sm);
}

/* 底部信息 */
.footer {
  position: absolute;
  bottom: var(--spacing-lg);
  left: 0;
  right: 0;
  text-align: center;
  color: white;
  font-size: 14px;
  z-index: 1;
  animation-delay: 0.3s;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    padding: var(--spacing-xl);
  }

  .demo-badges {
    gap: 8px;
  }

  .demo-badge {
    padding: 10px 12px;
  }
}
</style>
