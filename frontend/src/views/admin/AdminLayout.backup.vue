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
}

.header {
  background-color: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  padding: 0 16px;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.spacer {
  flex: 1;
}

/* 菜单图标样式 */
.el-menu-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
}

.el-menu-item span {
  font-size: 14px;
}
</style>
