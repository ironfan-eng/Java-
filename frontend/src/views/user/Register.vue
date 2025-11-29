<template>
  <div class="page">
    <el-card class="card">
      <h2>用户注册</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="选填：手机号" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="选填：昵称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">注册</el-button>
          <el-button type="text" @click="$router.push('/login')">已有账号？去登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiRegister } from '../../api/index.js';
import { useUserStore } from '../../store/user.js';

const router = useRouter();
const userStore = useUserStore();

const formRef = ref();
const loading = ref(false);
const form = ref({
  username: '',
  password: '',
  phone: '',
  nickname: ''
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
      const res = await apiRegister(form.value);
      const user = res.data.data;
      userStore.setUser(user);
      localStorage.setItem('token', 'user');
      ElMessage.success('注册并登录成功，已赠送积分');
      router.push('/');
    } catch (error) {
      // 错误已经在拦截器中处理并显示，这里只需要捕获避免未处理的promise rejection
      console.error('注册失败:', error);
    } finally {
      loading.value = false;
    }
  });
};
</script>

<style scoped>
.page {
  display: flex;
  justify-content: center;
  padding: 40px 16px;
}

.card {
  width: 400px;
}
</style>
