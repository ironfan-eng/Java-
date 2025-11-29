<template>
  <div class="login-page">
    <div class="login-background">
      <div class="login-container">
        <div class="login-card">
          <div class="login-header">
            <div class="logo-icon">🍿</div>
            <h2>欢迎登录</h2>
            <p class="subtitle">校园零食电商平台</p>
          </div>
          
          <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
            <el-form-item prop="username">
              <el-input 
                v-model="form.username" 
                size="large" 
                placeholder="请输入用户名"
                clearable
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
                size="large" 
                placeholder="请输入密码"
                show-password
                @keyup.enter="onSubmit"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-button 
              type="primary" 
              size="large" 
              class="login-btn" 
              :loading="loading" 
              @click="onSubmit"
            >
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form>
          
          <div class="login-footer">
            <span>还没有账号？</span>
            <el-link type="primary" :underline="false" @click="$router.push('/register')">
              立即注册
            </el-link>
          </div>
          
          <div class="back-home">
            <el-link :underline="false" @click="$router.push('/')">
              <el-icon><HomeFilled /></el-icon>
              返回首页
            </el-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { User, Lock, HomeFilled } from '@element-plus/icons-vue';
import { apiLogin } from '../../api/index.js';
import { useUserStore } from '../../store/user.js';

const router = useRouter();
const userStore = useUserStore();

const formRef = ref();
const loading = ref(false);
const form = ref({
  username: '',
  password: ''
});

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
};

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    loading.value = true;
    try {
      const res = await apiLogin(form.value);
      const user = res.data.data;
      userStore.setUser(user);
      localStorage.setItem('token', 'user');
      ElMessage.success('登录成功');
      router.push('/');
    } catch (error) {
      // 错误已经在拦截器中处理并显示，这里只需要捕获避免未处理的promise rejection
      console.error('登录失败:', error);
    } finally {
      loading.value = false;
    }
  });
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: var(--spacing-xl);
}

.login-background {
  width: 100%;
  max-width: 1200px;
  display: flex;
  justify-content: center;
}

.login-container {
  width: 100%;
  max-width: 420px;
}

.login-card {
  background: white;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-xl);
  padding: var(--spacing-3xl) var(--spacing-2xl);
  animation: fadeInUp 0.5s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: var(--spacing-2xl);
}

.logo-icon {
  font-size: 64px;
  margin-bottom: var(--spacing-base);
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.login-header h2 {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
}

.subtitle {
  margin: 0;
  font-size: var(--font-size-base);
  color: var(--text-secondary);
}

.login-form {
  margin-bottom: var(--spacing-xl);
}

.login-form .el-form-item {
  margin-bottom: var(--spacing-lg);
}

.login-btn {
  width: 100%;
  margin-top: var(--spacing-base);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all var(--transition-base);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.login-footer {
  text-align: center;
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-xl);
  border-top: 1px solid var(--border-lighter);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.login-footer span {
  margin-right: var(--spacing-xs);
}

.back-home {
  text-align: center;
  margin-top: var(--spacing-base);
}

.back-home .el-link {
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: all var(--transition-fast);
}

.back-home .el-link:hover {
  color: var(--primary-color);
}

@media (max-width: 480px) {
  .login-card {
    padding: var(--spacing-2xl) var(--spacing-lg);
  }
  
  .logo-icon {
    font-size: 48px;
  }
  
  .login-header h2 {
    font-size: var(--font-size-2xl);
  }
}
</style>
