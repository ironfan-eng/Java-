<template>
  <div class="home-page">
    <!-- 顶部导航栏 -->
    <header class="top-navbar">
      <div class="navbar-container">
        <div class="navbar-brand">
          <span class="brand-icon">🍿</span>
          <h1 class="brand-title">校园零食电商</h1>
        </div>
        
        <nav class="navbar-nav">
          <el-button
            v-if="!userStore.user && !isUserLoggedIn"
            text
            @click="$router.push('/admin/login')"
          >
            <el-icon><Setting /></el-icon>
            管理端
          </el-button>
          
          <!-- 全部商品按钮 - 所有用户可见 -->
          <el-button type="success" @click="$router.push('/products')">
            <el-icon><ShoppingBag /></el-icon>
            全部商品
          </el-button>
          
          <template v-if="userStore.user">
            <div class="user-welcome">
              <el-avatar :size="32">{{ (userStore.user.nickname || userStore.user.username).charAt(0) }}</el-avatar>
              <span class="user-name">{{ userStore.user.nickname || userStore.user.username }}</span>
            </div>
            <el-button type="primary" @click="$router.push('/user/center')">
              <el-icon><User /></el-icon>
              个人中心
            </el-button>
            <el-button type="warning" @click="$router.push('/points-mall')">
              <el-icon><Present /></el-icon>
              积分商城
            </el-button>
            <el-button @click="$router.push('/orders')">
              <el-icon><Document /></el-icon>
              我的订单
            </el-button>
            <el-button @click="onLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </template>
          
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">
              <el-icon><UserFilled /></el-icon>
              登录
            </el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </template>
        </nav>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="content-container">
        <!-- 会员日横幅 -->
        <div v-if="isMemberDay" class="member-day-banner">
          <div class="banner-content">
            <div class="banner-icon">🎉</div>
            <div class="banner-text">
              <h3>今天是会员日！</h3>
              <p>所有会员商品折上折88折，快来抢购吧！</p>
            </div>
          </div>
        </div>

        <!-- 秒杀入口横幅 -->
        <div class="flash-sale-section" @click="$router.push('/flash-sale')">
          <div class="flash-sale-bg">
            <div class="flash-sale-content">
              <div class="flash-icon-wrapper">
                <el-icon class="flash-icon"><Timer /></el-icon>
              </div>
              <div class="flash-info">
                <h2>每日秒杀</h2>
                <p class="flash-time">{{ flashSaleText }}</p>
                <p class="flash-hint">限时抢购，手慢无！</p>
              </div>
              <el-button type="danger" size="large" class="flash-btn">
                立即抢购
                <el-icon class="ml-1"><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <!-- 三栏布局 -->
        <div class="three-column-layout">
          <!-- 左侧：分类导航 -->
          <aside class="category-sidebar">
            <div class="sidebar-card">
              <div class="sidebar-header">
                <el-icon><Grid /></el-icon>
                <h3>商品分类</h3>
              </div>
              <el-menu
                class="category-menu"
                @select="onSelectCategory"
              >
                <el-menu-item
                  v-for="c in flatCategories"
                  :key="c.id"
                  :index="String(c.id)"
                >
                  <span>{{ c.name }}</span>
                </el-menu-item>
              </el-menu>
            </div>
          </aside>

          <!-- 中间：商品列表 -->
          <section class="product-section">
            <div class="section-header">
              <h2>
                <el-icon><ShoppingBag /></el-icon>
                最新商品
              </h2>
            </div>
            
            <div class="product-grid">
              <div
                v-for="p in products"
                :key="p.id"
                class="product-card"
              >
                <div class="product-image" @click="goProduct(p.id)">
                  <img :src="p.imageUrl || defaultImg" :alt="p.name" />
                  <div class="product-overlay">
                    <el-button type="primary" circle>
                      <el-icon><View /></el-icon>
                    </el-button>
                  </div>
                </div>
                <div class="product-info">
                  <h4 class="product-name" @click="goProduct(p.id)">{{ p.name }}</h4>
                  <div class="product-footer">
                    <span class="product-price">￥{{ p.price }}</span>
                    <el-button
                      type="primary"
                      size="small"
                      @click="addToCart(p.id)"
                      class="add-cart-btn"
                    >
                      <el-icon><ShoppingCart /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </section>

          <!-- 右侧：购物车和积分榜 -->
          <aside class="right-sidebar">
            <!-- 购物车预览 -->
            <div class="sidebar-card cart-preview-card">
              <div class="sidebar-header">
                <el-icon><ShoppingCart /></el-icon>
                <h3>购物车</h3>
                <el-badge v-if="cartItems.length" :value="cartItems.length" class="badge" />
              </div>
              
              <template v-if="userStore.user">
                <div v-if="cartItems.length === 0" class="empty-cart">
                  <el-icon class="empty-icon"><ShoppingCartFull /></el-icon>
                  <p>购物车空空如也</p>
                </div>
                
                <div v-else class="cart-content">
                  <div class="cart-items">
                    <div
                      v-for="item in cartItems"
                      :key="item.id"
                      class="cart-item"
                    >
                      <span class="item-name">{{ item.productName }}</span>
                      <span class="item-qty">x{{ item.quantity }}</span>
                      <span class="item-price">
                        ￥{{ (Number(item.price || 0) * Number(item.quantity || 0)).toFixed(2) }}
                      </span>
                    </div>
                  </div>
                  
                  <div class="cart-footer">
                    <div class="cart-total">
                      <span>合计：</span>
                      <span class="total-price">￥{{ cartTotalPrice.toFixed(2) }}</span>
                    </div>
                    <el-button type="primary" @click="goCart" class="go-cart-btn">
                      去购物车
                      <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </div>
              </template>
              
              <div v-else class="empty-cart">
                <el-icon class="empty-icon"><User /></el-icon>
                <p>登录后查看购物车</p>
              </div>
            </div>

            <!-- 积分榜 -->
            <div class="sidebar-card rank-card">
              <div class="sidebar-header">
                <el-icon><TrophyBase /></el-icon>
                <h3>本周积分榜</h3>
              </div>
              
              <div v-if="ranks.length === 0" class="empty-rank">
                <p>暂无数据</p>
              </div>
              
              <ol v-else class="rank-list">
                <li v-for="(r, idx) in ranks" :key="r.id" class="rank-item">
                  <span class="rank-badge" :class="`rank-${idx + 1}`">{{ idx + 1 }}</span>
                  <span class="rank-name">{{ r.nickname || r.username }}</span>
                  <span class="rank-score">{{ r.integral }}</span>
                </li>
              </ol>
            </div>

            <!-- 积分商城推广 -->
            <div class="sidebar-card points-promo-card" @click="$router.push('/points-mall')">
              <div class="promo-bg">
                <div class="promo-content">
                  <div class="promo-icon">
                    <el-icon><Present /></el-icon>
                  </div>
                  <h3>积分商城</h3>
                  <p>消费即得积分<br/>积分换好礼</p>
                  <el-button type="warning" round>
                    立即兑换
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
          </aside>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import {
  Setting, User, Present, Document, SwitchButton, UserFilled,
  Timer, Grid, ShoppingBag, View, ShoppingCart, ShoppingCartFull,
  TrophyBase, ArrowRight
} from '@element-plus/icons-vue';
import { apiCategoryTree, apiProducts, apiCartAdd, apiCartList, apiPointsRankTop10 } from '../../api/index.js';
import { useUserStore } from '../../store/user.js';

const router = useRouter();
const userStore = useUserStore();

const categories = ref([]);
const products = ref([]);
const ranks = ref([]);
const cartItems = ref([]);
const defaultImg = 'https://via.placeholder.com/150x100?text=Snack';

const isUserLoggedIn = computed(() => !!localStorage.getItem('token'));

const isMemberDay = computed(() => {
  const today = new Date();
  return today.getDate() === 8;
});

const flashSaleText = computed(() => {
  const hour = new Date().getHours();
  if (hour >= 10 && hour < 12) {
    return '10:00-12:00场进行中';
  } else if (hour >= 20 && hour < 22) {
    return '20:00-22:00场进行中';
  } else if (hour < 10) {
    return '今日10:00开抢';
  } else if (hour < 20) {
    return '今日20:00开抢';
  } else {
    return '明日10:00开抢';
  }
});

const flatCategories = computed(() => {
  const result = [];
  const dfs = (nodes) => {
    nodes.forEach((n) => {
      result.push({ id: n.id, name: n.name });
      if (n.children && n.children.length) dfs(n.children);
    });
  };
  dfs(categories.value || []);
  return result;
});

const loadData = async () => {
  const [catRes, prodRes, rankRes] = await Promise.all([
    apiCategoryTree(),
    apiProducts({}),
    apiPointsRankTop10()
  ]);
  categories.value = catRes.data.data || [];
  products.value = (prodRes.data.data || []).slice(0, 6);
  ranks.value = rankRes.data.data || [];
};

const onSelectCategory = (id) => {
  router.push({ name: 'ProductList', query: { categoryId: id } });
};

const goProduct = (id) => {
  router.push({ name: 'ProductDetail', params: { id } });
};

const addToCart = async (productId) => {
  try {
    await apiCartAdd({ productId, quantity: 1 });
    ElMessage.success('已加入购物车');
    loadCart();
  } catch (e) {
    // 错误提示已在拦截器中处理
  }
};

const loadCart = async () => {
  if (!localStorage.getItem('token')) {
    cartItems.value = [];
    return;
  }
  try {
    const res = await apiCartList();
    cartItems.value = res.data.data || [];
  } catch (e) {
    cartItems.value = [];
  }
};

const cartTotalPrice = computed(() =>
  cartItems.value.reduce(
    (sum, it) => sum + Number(it.price || 0) * Number(it.quantity || 0),
    0
  )
);

const goCart = () => {
  router.push('/cart');
};

const onLogout = async () => {
  await userStore.logout();
  router.push('/');
};

onMounted(() => {
  loadData();
  loadCart();
});
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.home-page {
  min-height: 100vh;
  background: var(--bg-page);
}

/* ==================== 顶部导航栏 ==================== */
.top-navbar {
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
}

.brand-icon {
  font-size: 32px;
}

.brand-title {
  margin: 0;
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
}

.navbar-nav {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.user-welcome {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-xs) var(--spacing-base);
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-round);
}

.user-name {
  color: white;
  font-weight: var(--font-weight-medium);
}

/* ==================== 主内容区 ==================== */
.main-content {
  padding: var(--spacing-xl) 0;
}

.content-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 var(--spacing-xl);
}

/* ==================== 会员日横幅 ==================== */
.member-day-banner {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
  border-radius: var(--radius-lg);
  padding: var(--spacing-xl);
  margin-bottom: var(--spacing-xl);
  box-shadow: var(--shadow-base);
}

.banner-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-base);
  color: white;
}

.banner-icon {
  font-size: 48px;
}

.banner-text h3 {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
}

.banner-text p {
  margin: 0;
  font-size: var(--font-size-base);
  opacity: 0.9;
}

/* ==================== 秒杀横幅 ==================== */
.flash-sale-section {
  margin-bottom: var(--spacing-xl);
  cursor: pointer;
  transition: all var(--transition-base);
}

.flash-sale-section:hover {
  transform: translateY(-2px);
}

.flash-sale-bg {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: var(--radius-lg);
  padding: var(--spacing-2xl);
  box-shadow: var(--shadow-base);
}

.flash-sale-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-xl);
  color: white;
}

.flash-icon-wrapper {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.flash-icon {
  font-size: 48px;
}

.flash-info {
  flex: 1;
}

.flash-info h2 {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
}

.flash-time {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-medium);
}

.flash-hint {
  margin: 0;
  font-size: var(--font-size-sm);
  opacity: 0.9;
}

.flash-btn {
  padding: var(--spacing-base) var(--spacing-2xl);
  font-weight: var(--font-weight-semibold);
}

.ml-1 {
  margin-left: var(--spacing-xs);
}

/* ==================== 三栏布局 ==================== */
.three-column-layout {
  display: grid;
  grid-template-columns: 220px 1fr 280px;
  gap: var(--spacing-xl);
}

/* ==================== 侧边栏卡片 ==================== */
.sidebar-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  overflow: hidden;
  margin-bottom: var(--spacing-base);
  transition: all var(--transition-base);
}

.sidebar-card:hover {
  box-shadow: var(--shadow-md);
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-base) var(--spacing-lg);
  border-bottom: 1px solid var(--border-lighter);
  background: var(--bg-page);
}

.sidebar-header h3 {
  margin: 0;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  flex: 1;
}

.badge {
  margin-left: auto;
}

/* ==================== 分类菜单 ==================== */
.category-menu {
  border: none;
}

.category-menu .el-menu-item {
  height: 40px;
  line-height: 40px;
  padding: 0 var(--spacing-lg);
  transition: all var(--transition-fast);
}

.category-menu .el-menu-item:hover {
  background: linear-gradient(90deg, var(--primary-lighter) 0%, transparent 100%);
}

/* ==================== 商品区域 ==================== */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-lg);
}

.section-header h2 {
  margin: 0;
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-lg);
}

.product-card {
  background: white;
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-base);
  transition: all var(--transition-base);
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.product-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  cursor: pointer;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all var(--transition-base);
}

.product-card:hover .product-image img {
  transform: scale(1.1);
}

.product-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all var(--transition-base);
}

.product-card:hover .product-overlay {
  opacity: 1;
}

.product-info {
  padding: var(--spacing-base);
}

.product-name {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-name:hover {
  color: var(--primary-color);
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-price {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.add-cart-btn {
  border-radius: var(--radius-round);
}

/* ==================== 购物车预览 ==================== */
.empty-cart {
  padding: var(--spacing-2xl) var(--spacing-base);
  text-align: center;
  color: var(--text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: var(--spacing-sm);
  opacity: 0.5;
}

.cart-content {
  padding: var(--spacing-base);
}

.cart-items {
  max-height: 200px;
  overflow-y: auto;
  margin-bottom: var(--spacing-base);
}

.cart-item {
  display: flex;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--border-extra-light);
}

.cart-item:last-child {
  border-bottom: none;
}

.item-name {
  flex: 1;
  font-size: var(--font-size-sm);
  color: var(--text-regular);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-qty {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.item-price {
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--danger-color);
}

.cart-footer {
  padding-top: var(--spacing-base);
  border-top: 2px solid var(--border-lighter);
}

.cart-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-base);
  font-size: var(--font-size-base);
}

.total-price {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.go-cart-btn {
  width: 100%;
}

/* ==================== 积分榜 ==================== */
.empty-rank {
  padding: var(--spacing-xl);
  text-align: center;
  color: var(--text-secondary);
}

.rank-list {
  list-style: none;
  padding: var(--spacing-base);
  margin: 0;
  max-height: 400px;
  overflow-y: auto;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) 0;
  transition: all var(--transition-fast);
}

.rank-item:hover {
  background: var(--bg-page);
  padding-left: var(--spacing-sm);
  padding-right: var(--spacing-sm);
  border-radius: var(--radius-sm);
}

.rank-badge {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-bold);
  color: white;
  background: var(--text-secondary);
}

.rank-badge.rank-1 {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.rank-badge.rank-2 {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.rank-badge.rank-3 {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.rank-name {
  flex: 1;
  font-size: var(--font-size-base);
  color: var(--text-regular);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rank-score {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--primary-color);
}

/* ==================== 积分商城推广 ==================== */
.points-promo-card {
  cursor: pointer;
}

.promo-bg {
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  padding: var(--spacing-xl);
  text-align: center;
}

.promo-content {
  color: var(--text-primary);
}

.promo-icon {
  font-size: 48px;
  margin-bottom: var(--spacing-base);
}

.promo-content h3 {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
}

.promo-content p {
  margin: 0 0 var(--spacing-base);
  font-size: var(--font-size-sm);
  line-height: 1.6;
  opacity: 0.8;
}

/* ==================== 响应式 ==================== */
@media (max-width: 1200px) {
  .three-column-layout {
    grid-template-columns: 1fr;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .navbar-brand .brand-title {
    display: none;
  }
  
  .product-grid {
    grid-template-columns: 1fr;
  }
  
  .navbar-nav {
    flex-wrap: wrap;
  }
}
</style>
