<template>
  <el-container class="layout">
    <el-aside width="200px">
      <el-menu router default-active="/admin/dashboard">
        <el-menu-item index="/admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <el-icon><ShoppingBag /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/flash-sale">
          <el-icon><Timer /></el-icon>
          <span>秒杀管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/points">
          <el-icon><Present /></el-icon>
          <span>积分商城</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Grid /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="title">管理后台</div>
        <div class="spacer" />
        <el-button type="text" @click="logout">退出</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { useAdminStore } from '../../store/admin.js';
import { apiAdminLogout } from '../../api/index.js';
import { 
  Odometer, 
  ShoppingBag, 
  Timer, 
  Present, 
  Document, 
  UserFilled, 
  Grid 
} from '@element-plus/icons-vue';

const router = useRouter();
const adminStore = useAdminStore();

const logout = async () => {
  try {
    await apiAdminLogout();
  } catch (e) {
    // ignore, message handled by interceptor
  }
  adminStore.logout();
  router.push('/');
};
</script>

<style scoped>
.layout {
  height: 100vh;
  background: var(--bg-page);
}

.el-aside {
  background: white;
  box-shadow: var(--shadow-base);
  border-right: 1px solid var(--border-lighter);
}

.el-menu {
  border-right: none;
  padding: var(--spacing-sm) 0;
}

.el-menu-item {
  height: 48px;
  line-height: 48px;
  margin: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.el-menu-item:hover {
  background: linear-gradient(90deg, var(--primary-lighter) 0%, transparent 100%);
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
}

.el-menu-item.is-active .el-icon,
.el-menu-item.is-active span {
  color: white;
}

.header {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-xl);
  box-shadow: var(--shadow-base);
}

.title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
}

.spacer {
  flex: 1;
}

.header .el-button {
  color: white;
}

.header .el-button:hover {
  background: rgba(255, 255, 255, 0.1);
}

.el-main {
  background: var(--bg-page);
  padding: 0;
  overflow-y: auto;
}

/* 菜单图标样式 */
.el-menu-item .el-icon {
  margin-right: var(--spacing-sm);
  font-size: 18px;
}

.el-menu-item span {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
}
</style>
