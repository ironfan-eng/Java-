<template>
  <div>
    <header class="app-header">
      <div class="app-header-left">
        <button
          v-if="showBack"
          class="back-btn"
          type="button"
          @click="goBack"
        >
          返回
        </button>
        <h1 class="app-title">校园零食电商平台</h1>
      </div>
      <div class="app-header-right">
        <!-- <button
          v-if="isAdminLoggedIn"
          class="admin-link admin-btn"
          type="button"
          @click="onAdminLogout"
        >
          退出
        </button> -->
        <!-- <router-link
          v-else-if="!isUserLoggedIn"
          class="admin-link"
          to="/admin/login"
        >
          管理端登录
        </router-link> -->
      </div>
    </header>
    <router-view />
  </div>
  
</template>

<script setup>
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAdminStore } from './store/admin.js';
import { apiAdminLogout } from './api/index.js';

const route = useRoute();
const router = useRouter();
const adminStore = useAdminStore();

const isAdminLoggedIn = computed(
  () => !!adminStore.adminInfo || !!localStorage.getItem('adminToken')
);

const isUserLoggedIn = computed(() => !!localStorage.getItem('token'));

const showBack = computed(() => route.path !== '/');

const goBack = () => {
  router.back();
};

const onAdminLogout = async () => {
  try {
    await apiAdminLogout();
  } catch (e) {
    // 错误提示已由拦截器处理
  }
  adminStore.logout();
  router.push('/');
};
</script>

<style>
  body {
    margin: 0;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans', sans-serif;
  }

  .app-header {
    padding: 12px 24px;
    background-color: #409eff;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .app-header-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .app-title {
    margin: 0;
    font-size: 20px;
  }

  .app-header-right {
    display: flex;
    align-items: center;
  }

  .admin-link {
    color: #fff;
    text-decoration: none;
    padding: 4px 10px;
    border: 1px solid #fff;
    border-radius: 4px;
    font-size: 14px;
  }

  .admin-link:hover {
    background-color: rgba(255, 255, 255, 0.2);
  }

  .back-btn {
    background: transparent;
    border: 1px solid #fff;
    color: #fff;
    border-radius: 4px;
    padding: 4px 10px;
    cursor: pointer;
    font-size: 14px;
  }

  .back-btn:hover {
    background-color: rgba(255, 255, 255, 0.2);
  }
</style>
