<template>
  <div class="points-mall-page">
    <div class="page-container">
      <div class="points-banner">
        <div class="banner-content">
          <h1>🎁 积分商城</h1>
          <p v-if="user">当前积分：<span class="points">{{ user.integral }}</span></p>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="points-tabs">
        <el-tab-pane label="积分商城" name="mall">
          <div v-if="!products.length" class="empty-state">
            <div class="empty-icon">🎁</div>
            <p>暂无积分商品</p>
          </div>
          <div v-else class="product-grid">
            <div v-for="p in products" :key="p.id" class="product-card-modern">
              <div class="product-image">
                <img :src="p.imageUrl || defaultImg" :alt="p.name" />
                <div v-if="p.stock === 0" class="sold-out">已售罄</div>
              </div>
              <div class="product-info">
                <h4 class="product-name">{{ p.name }}</h4>
                <p class="product-desc">{{ p.description }}</p>
                <div class="product-footer">
                  <div class="points-info">
                    <span class="points-price">{{ p.requiredIntegral }} 积分</span>
                    <span class="stock-info">库存：{{ p.stock }}</span>
                  </div>
                  <el-button
                    type="warning"
                    size="small"
                    @click="exchange(p.id)"
                    :disabled="p.stock === 0 || !user || user.integral < p.requiredIntegral"
                    class="exchange-btn"
                  >
                    {{ p.stock === 0 ? '已兑完' : '立即兑换' }}
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="兑换记录" name="records">
          <div v-if="!exchangeOrders.length" class="empty-state">
            <div class="empty-icon">📝</div>
            <p>暂无兑换记录</p>
          </div>
          <div v-else class="record-list">
            <div v-for="r in exchangeOrders" :key="r.id" class="record-card">
              <div class="record-left">
                <img v-if="r.imageUrl" :src="r.imageUrl" class="record-img" />
                <div class="record-info">
                  <h4>{{ r.productName }}</h4>
                  <p class="order-no">订单号：{{ r.orderNo }}</p>
                  <p class="record-time">{{ r.createTime }}</p>
                </div>
              </div>
              <div class="record-right">
                <div class="record-points">-{{ r.integralCost }} 积分</div>
                <el-tag :type="getStatusType(r.status)">{{ getStatusText(r.status) }}</el-tag>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { apiPointsMall, apiPointsExchange, apiUserProfile, apiExchangeOrders } from '../../api/index.js';

const activeTab = ref('mall');
const products = ref([]);
const user = ref(null);
const exchangeOrders = ref([]);
const defaultImg = 'https://via.placeholder.com/150x100?text=Points';

const loadData = async () => {
  const [mallRes, userRes] = await Promise.all([
    apiPointsMall(),
    apiUserProfile()
  ]);
  products.value = mallRes.data.data || [];
  user.value = userRes.data.data;
};

const loadExchangeOrders = async () => {
  try {
    const res = await apiExchangeOrders();
    exchangeOrders.value = res.data.data || [];
  } catch (error) {
    console.error('加载兑换记录失败', error);
  }
};

const exchange = async (id) => {
  await apiPointsExchange(id);
  ElMessage.success('兑换成功！可在"我的订单"中查看兑换记录');
  loadData();
  loadExchangeOrders(); // 重新加载兑换记录
};

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning';
    case 1: return 'primary';
    case 2: return 'success';
    default: return 'info';
  }
};

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待发货';
    case 1: return '已发货';
    case 2: return '已完成';
    default: return '未知';
  }
};

watch(activeTab, (newTab) => {
  if (newTab === 'records') {
    loadExchangeOrders();
  }
});

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.points-mall-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl) 0;
}

.points-banner {
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  border-radius: var(--radius-lg);
  padding: var(--spacing-3xl);
  margin-bottom: var(--spacing-xl);
  text-align: center;
  box-shadow: var(--shadow-base);
}

.points-banner h1 {
  margin: 0 0 var(--spacing-base);
  font-size: var(--font-size-4xl);
  color: var(--text-primary);
}

.points-banner p {
  margin: 0;
  font-size: var(--font-size-lg);
}

.points {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.points-tabs {
  background: white;
  border-radius: var(--radius-md);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-base);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: var(--spacing-lg);
  margin-top: var(--spacing-xl);
}

.sold-out {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
}

.product-desc {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: var(--spacing-sm) 0;
  min-height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.points-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.points-price {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--warning-color);
}

.stock-info {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

.exchange-btn {
  width: 100%;
  margin-top: var(--spacing-sm);
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-base);
  margin-top: var(--spacing-xl);
}

.record-card {
  background: white;
  border: 1px solid var(--border-lighter);
  border-radius: var(--radius-md);
  padding: var(--spacing-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all var(--transition-base);
}

.record-card:hover {
  box-shadow: var(--shadow-base);
  border-color: var(--primary-color);
}

.record-left {
  display: flex;
  gap: var(--spacing-base);
  align-items: center;
  flex: 1;
}

.record-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.record-info h4 {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-base);
  color: var(--text-primary);
}

.order-no,
.record-time {
  margin: 0;
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
}

.record-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--spacing-sm);
}

.record-points {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.empty-state {
  padding: var(--spacing-3xl);
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: var(--spacing-base);
  opacity: 0.5;
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .record-card {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .record-right {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
