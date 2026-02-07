<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="page-card user-card">
          <div class="user-avatar">
            <el-avatar :size="80" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); font-size: 32px">
              {{ userStore.realName?.charAt(0) }}
            </el-avatar>
          </div>
          <div class="user-info">
            <h3>{{ userStore.realName }}</h3>
            <p class="username">@{{ userStore.username }}</p>
            <div class="role-tags">
              <el-tag v-for="role in userStore.roles" :key="role" size="small" style="margin: 2px">
                {{ getRoleName(role) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">🔐 修改密码</span>
            </div>
          </template>
          
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 400px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="form.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" placeholder="6-20位密码" show-password />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入新密码" show-password />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSubmit" :loading="loading">确认修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { changePassword } from '../api/auth'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const roleNameMap = {
  'ADMIN': '管理员',
  'AUDITOR': '审批人',
  'WAREHOUSE': '仓库管理员',
  'COURIER': '配送员',
  'REQUESTER': '申领人'
}

const getRoleName = (role) => roleNameMap[role] || role

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await changePassword({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword
    })
    ElMessage.success('密码修改成功')
    resetForm()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
}
</script>

<style scoped>
.user-card {
  text-align: center;
  padding: 20px 0;
}

.user-avatar {
  margin-bottom: 16px;
}

.user-info h3 {
  margin: 0 0 4px 0;
  font-size: 20px;
  color: #1a1a2e;
}

.user-info .username {
  color: #999;
  font-size: 14px;
  margin: 0 0 12px 0;
}

.role-tags {
  margin-top: 8px;
}
</style>
