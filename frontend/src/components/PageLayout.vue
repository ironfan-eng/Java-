<template>
  <div class="page-layout">
    <!-- 顶部导航栏 -->
    <header class="page-navbar" v-if="!hideNav">
      <div class="navbar-container">
        <div class="navbar-brand" @click="$router.push('/')">
          <span class="brand-icon">🍿</span>
          <h1 class="brand-title">校园零食电商</h1>
        </div>
        
        <nav class="navbar-actions">
          <slot name="nav-actions">
            <el-button type="primary" size="small" @click="$router.push('/')">
              <el-icon><HomeFilled /></el-icon>
              返回首页
            </el-button>
          </slot>
        </nav>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="page-main" :class="{ 'full-height': fullHeight }">
      <div :class="containerClass">
        <slot></slot>
      </div>
    </main>

    <!-- 底部（可选） -->
    <footer class="page-footer" v-if="showFooter">
      <p>&copy; 2024 校园零食电商平台 | 所有权利保留</p>
    </footer>
  </div>
</template>

<script setup>
import { HomeFilled } from '@element-plus/icons-vue';

defineProps({
  hideNav: {
    type: Boolean,
    default: false
  },
  showFooter: {
    type: Boolean,
    default: false
  },
  fullHeight: {
    type: Boolean,
    default: false
  },
  containerClass: {
    type: String,
    default: 'page-container'
  }
});
</script>

<style scoped>
.page-layout {
  min-height: 100vh;
  background: var(--bg-page);
  display: flex;
  flex-direction: column;
}

.page-navbar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: var(--shadow-base);
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
}

.navbar-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-base) var(--spacing-xl);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  color: white;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.navbar-brand:hover {
  opacity: 0.9;
}

.brand-icon {
  font-size: 28px;
}

.brand-title {
  margin: 0;
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
}

.page-main {
  flex: 1;
  padding: var(--spacing-2xl) 0;
}

.page-main.full-height {
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 var(--spacing-xl);
}

.page-footer {
  background: white;
  padding: var(--spacing-xl);
  text-align: center;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  border-top: 1px solid var(--border-lighter);
}

@media (max-width: 768px) {
  .brand-title {
    display: none;
  }
  
  .page-container {
    padding: 0 var(--spacing-base);
  }
}
</style>
