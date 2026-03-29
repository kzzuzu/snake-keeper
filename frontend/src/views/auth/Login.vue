<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-header">
        <h1>🐍 Snake Keeper</h1>
        <p>請登入以繼續</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="帳號" prop="username">
          <el-input
            v-model="form.username"
            placeholder="請輸入帳號"
            :prefix-icon="User"
            autofocus
          />
        </el-form-item>

        <el-form-item label="密碼" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="請輸入密碼"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="rememberMe">記住帳號密碼</el-checkbox>
        </el-form-item>

        <el-button
          type="primary"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登入
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '@/api/authApi'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(false)

const form = ref({ username: '', password: '' })

onMounted(() => {
  const saved = localStorage.getItem('remembered_credentials')
  if (saved) {
    const { username, password } = JSON.parse(saved)
    form.value.username = username
    form.value.password = password
    rememberMe.value = true
  }
})

const rules: FormRules = {
  username: [{ required: true, message: '請輸入帳號', trigger: 'blur' }],
  password: [{ required: true, message: '請輸入密碼', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await authApi.login(form.value)
    if (res.code === 200) {
      const { token, username, displayName, role } = res.data
      if (rememberMe.value) {
        localStorage.setItem('remembered_credentials', JSON.stringify({ username: form.value.username, password: form.value.password }))
      } else {
        localStorage.removeItem('remembered_credentials')
      }
      authStore.setAuth(token, username, displayName, role)
      ElMessage.success('登入成功')
      const redirect = (route.query.redirect as string) || '/feeding'
      router.push(redirect)
    } else {
      ElMessage.error(res.message || '登入失敗')
    }
  } catch {
    ElMessage.error('帳號或密碼錯誤')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f2f5;
}

.login-card {
  width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.login-header h1 {
  margin: 0 0 8px;
  font-size: 28px;
  color: #303133;
}

.login-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.login-btn {
  width: 100%;
  margin-top: 8px;
}
</style>
