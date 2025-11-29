<template>
  <div class="home">
    <el-row justify="space-between" align="middle" class="home-top">
      <div class="title">校园零食电商平台</div>
      <div class="right-area">
        <el-button
          v-if="!userStore.user && !isUserLoggedIn"
          type="text"
          @click="$router.push('/admin/login')"
        >进入管理端</el-button>
        <template v-if="userStore.user">
          <span class="welcome">欢迎，{{ userStore.user.nickname || userStore.user.username }}</span>
          <el-button type="primary" @click="$router.push('/user/center')">个人中心</el-button>
          <el-button type="warning" @click="$router.push('/points-mall')">🎁 积分商城</el-button>
          <el-button @click="$router.push('/orders')">我的订单</el-button>
          <el-button @click="onLogout">退出登录</el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')">登录</el-button>
          <el-button @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-row>

    <!-- 会员日提示 -->
    <el-alert
      v-if="isMemberDay"
      type="error"
      :closable="false"
      style="margin-bottom: 16px;"
    >
      <template #title>
        <span style="font-size: 16px; font-weight: 600;">
          🎉 今天是会员日！所有会员商品折上折88折！
        </span>
      </template>
    </el-alert>

    <!-- 秒杀入口 -->
    <el-card class="flash-sale-banner" @click="$router.push('/flash-sale')">
      <div class="flash-banner-content">
        <div class="flash-icon">⚡</div>
        <div class="flash-text">
          <h3>每日秒杀</h3>
          <p>限时抢购，手慢无！{{ flashSaleText }}</p>
        </div>
        <el-button type="danger" size="large">立即抢购</el-button>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="4">
        <el-card class="block-card" header="商品分类">
          <el-menu @select="onSelectCategory">
            <el-menu-item
              v-for="c in flatCategories"
              :key="c.id"
              :index="String(c.id)"
            >
              {{ c.name }}
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card class="block-card" header="最新商品">
          <el-row :gutter="16">
            <el-col v-for="p in products" :key="p.id" :span="8" class="product-item">
              <el-card :body-style="{ padding: '8px' }" shadow="hover">
                <div class="p-img" @click="goProduct(p.id)">
                  <img :src="p.imageUrl || defaultImg" alt="" />
                </div>
                <div class="p-name" @click="goProduct(p.id)">{{ p.name }}</div>
                <div class="p-price">￥{{ p.price }}</div>
                <el-button type="primary" size="small" @click="addToCart(p.id)">加入购物车</el-button>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="block-card" header="购物车">
          <template v-if="userStore.user">
            <el-empty v-if="cartItems.length === 0" description="购物车空空如也" />
            <template v-else>
              <el-scrollbar height="180px">
                <div
                  v-for="item in cartItems"
                  :key="item.id"
                  class="cart-preview-item"
                >
                  <span class="cart-item-name">{{ item.productName }}</span>
                  <span class="cart-item-qty">x{{ item.quantity }}</span>
                  <span class="cart-item-price">
                    ￥{{ (Number(item.price || 0) * Number(item.quantity || 0)).toFixed(2) }}
                  </span>
                </div>
              </el-scrollbar>
              <div class="cart-preview-footer">
                <span>合计：<span class="cart-total">￥{{ cartTotalPrice.toFixed(2) }}</span></span>
                <el-button type="primary" size="small" @click="goCart">去购物车</el-button>
              </div>
            </template>
          </template>
          <template v-else>
            <el-empty description="登录后查看购物车" />
          </template>
        </el-card>

        <el-card class="block-card" header="本周积分榜 TOP10">
          <el-empty v-if="ranks.length === 0" description="暂无数据" />
          <el-scrollbar v-else height="260px">
            <ol class="rank-list">
              <li v-for="(r, idx) in ranks" :key="r.id">
                <span class="rank-index">{{ idx + 1 }}</span>
                <span class="rank-name">{{ r.nickname || r.username }}</span>
                <span class="rank-score">{{ r.integral }} 分</span>
              </li>
            </ol>
          </el-scrollbar>
        </el-card>

        <!-- 积分商城推广 -->
        <el-card class="block-card points-mall-promo" @click="$router.push('/points-mall')">
          <div class="promo-content">
            <div class="promo-icon">🎁</div>
            <div class="promo-text">
              <h3 style="margin: 0 0 8px 0; font-size: 18px;">积分商城</h3>
              <p style="margin: 0; font-size: 14px; color: #666;">
                消费即得积分<br/>
                积分换好礼
              </p>
            </div>
            <el-button type="warning" size="large">立即兑换</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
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
  if (!userStore.user && localStorage.getItem('token')) {
    userStore.fetchProfile().catch(() => {});
  }
  loadData();
  loadCart();
});
</script>

<style scoped>
.home {
  padding: 16px;
}

.home-top {
  margin-bottom: 16px;
}

.title {
  font-size: 20px;
  font-weight: 600;
}

.right-area {
  display: flex;
  align-items: center;
  gap: 8px;
}

.home-card {
  min-height: 200px;
}

.block-card {
  margin-bottom: 16px;
}

.flash-sale-banner {
  margin-bottom: 16px;
  cursor: pointer;
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
  border: none;
  transition: all 0.3s;
}

.flash-sale-banner:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.4);
}

.flash-banner-content {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 8px;
}

.flash-icon {
  font-size: 48px;
  animation: flash 1.5s infinite;
}

@keyframes flash {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

.flash-text {
  flex: 1;
  color: white;
}

.flash-text h3 {
  margin: 0 0 4px 0;
  font-size: 20px;
  font-weight: 600;
}

.flash-text p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.welcome {
  margin-right: 12px;
}

.product-item {
  margin-bottom: 12px;
}

.p-img {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  cursor: pointer;
}

.p-img img {
  max-width: 100%;
}

.p-name {
  font-size: 14px;
  margin: 4px 0;
  cursor: pointer;
}

.p-price {
  color: #f56c6c;
  margin-bottom: 4px;
}

.cart-preview-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 0;
  font-size: 13px;
}

.cart-item-name {
  flex: 1;
  margin-right: 4px;
}

.cart-item-qty {
  width: 40px;
  text-align: right;
}

.cart-item-price {
  width: 80px;
  text-align: right;
  color: #f56c6c;
}

.cart-preview-footer {
  margin-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-total {
  color: #f56c6c;
  font-weight: 600;
}

.rank-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.rank-list li {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
}

.rank-index {
  width: 24px;
}

.rank-name {
  flex: 1;
}

.rank-score {
  color: #f56c6c;
}

/* 积分商城推广卡片 */
.points-mall-promo {
  margin-top: 16px;
  cursor: pointer;
  transition: all 0.3s;
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  border: none;
}

.points-mall-promo:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(253, 203, 110, 0.4);
}

.promo-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
}

.promo-icon {
  font-size: 48px;
  line-height: 1;
}

.promo-text {
  flex: 1;
}

.promo-text h3 {
  color: #2d3436;
}

.promo-text p {
  color: #636e72;
  line-height: 1.6;
}
</style>
