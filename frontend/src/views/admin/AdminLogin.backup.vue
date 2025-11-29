<template>
  <div class="page">
    <el-card class="card">
      <h2>管理员登录</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAdminStore } from '../../store/admin.js';
import { apiAdminLogin } from '../../api/index.js';

const router = useRouter();
const adminStore = useAdminStore();

const formRef = ref();
const loading = ref(false);
const form = ref({
  username: '',
  password: ''
});

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
};

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    loading.value = true;
    try {
      const res = await apiAdminLogin(form.value);
      const body = res.data;
      if (!body || body.code !== 0) {
        ElMessage.warning(body && body.msg ? body.msg : '非管理员用户禁止登录后台');
        return;
      }
      const admin = body.data;
      adminStore.setAdminInfo(admin);
      localStorage.setItem('adminToken', 'admin');
      ElMessage.success('登录成功');
      router.push('/admin/dashboard');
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
