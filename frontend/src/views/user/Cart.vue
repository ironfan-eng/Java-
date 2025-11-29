<template>
  <div class="cart-page">
    <div class="page-container">
      <h1 class="page-title">
        <el-icon><ShoppingCart /></el-icon>
        购物车
      </h1>

      <div v-if="!items.length" class="empty-cart">
        <div class="empty-icon">🛒</div>
        <h3>购物车空空如也</h3>
        <p>快去挑选心仪的商品吧！</p>
        <el-button type="primary" size="large" @click="$router.push('/')">
          <el-icon><ShoppingBag /></el-icon>
          去逛逛
        </el-button>
      </div>

      <div v-else class="cart-layout">
        <div class="cart-items">
          <div v-for="item in items" :key="item.id" class="cart-item-card">
            <img :src="item.imageUrl || defaultImg" class="item-image" />
            <div class="item-info">
              <h4 class="item-name">{{ item.productName }}</h4>
              <div class="item-price">￥{{ item.price }}</div>
            </div>
            <div class="item-quantity">
              <el-input-number
                v-model="item.quantity"
                :min="1"
                :max="item.stock"
                @change="(val) => onQuantityChange(item, val)"
              />
            </div>
            <div class="item-total">
              ￥{{ (item.price * item.quantity).toFixed(2) }}
            </div>
            <el-button
              type="danger"
              text
              @click="removeItem(item.id)"
              class="item-remove"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <aside class="checkout-sidebar">
          <div class="checkout-card">
            <h3>结算信息</h3>
            
            <!-- 会员等级信息 -->
            <div v-if="userInfo" class="member-info">
              <div class="member-badge" :style="{ background: memberBadgeColor }">
                <span class="member-icon">{{ memberIcon }}</span>
                <span class="member-name">{{ memberLevelName }}</span>
              </div>
              <div class="member-discount" v-if="discountRate < 1">
                <el-icon><PriceTag /></el-icon>
                享受 {{ discountText }} 优惠
              </div>
              <div v-if="isMemberDay && userInfo.level > 0" class="member-day-tip">
                🎉 今天是会员日，再享88折！
              </div>
            </div>
            
            <div class="price-detail">
              <div class="price-row">
                <span>商品总计</span>
                <span>￥{{ totalPrice.toFixed(2) }}</span>
              </div>
              
              <div v-if="discountAmount > 0" class="price-row discount-row">
                <span>会员优惠</span>
                <span class="discount-amount">-￥{{ discountAmount.toFixed(2) }}</span>
              </div>
              
              <div class="price-row total-row">
                <span>应付金额</span>
                <span class="total-price">￥{{ finalPrice.toFixed(2) }}</span>
              </div>
              
              <div v-if="discountAmount > 0" class="save-tip">
                💰 已为您节省 ￥{{ discountAmount.toFixed(2) }}
              </div>
            </div>
            
            <el-button
              type="primary"
              size="large"
              class="checkout-btn gradient-btn primary-gradient"
              @click="checkoutOrder"
            >
              去结算 ({{ items.length }}件)
            </el-button>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { ShoppingCart, ShoppingBag, Delete, PriceTag } from '@element-plus/icons-vue';
import { apiCartList, apiCartUpdate, apiCartDelete, apiCheckout, apiUserProfile } from '../../api/index.js';

const router = useRouter();
const items = ref([]);
const userInfo = ref(null);
const defaultImg = 'https://via.placeholder.com/80x60?text=Snack';

// 判断是否是会员日（每月8日）
const isMemberDay = computed(() => {
  const today = new Date();
  return today.getDate() === 8;
});

const loadCart = async () => {
  const res = await apiCartList();
  items.value = res.data.data || [];
};

const loadUserInfo = async () => {
  try {
    const res = await apiUserProfile();
    userInfo.value = res.data.data;
  } catch (e) {
    console.error('Failed to load user info', e);
  }
};

const totalPrice = computed(() =>
  items.value.reduce((sum, it) => sum + Number(it.price || 0) * Number(it.quantity || 0), 0)
);

const onQuantityChange = async (row, val) => {
  if (!val) return;
  await apiCartUpdate({ id: row.id, quantity: val });
  ElMessage.success('已更新数量');
  loadCart();
};

const removeItem = async (id) => {
  await apiCartDelete(id);
  ElMessage.success('已删除');
  loadCart();
};

const checkoutOrder = async () => {
  if (!items.value.length) return;
  const res = await apiCheckout();
  const order = res.data.data;
  ElMessage.success('订单已生成，请支付');
  router.push({ name: 'OrderConfirm', query: { orderId: order.id } });
};

// 会员等级配置
const memberLevels = [
  { level: 0, name: '普通会员', icon: '👤', color: 'linear-gradient(135deg, #a8b5c8 0%, #c9d6e8 100%)', discount: 1.0 },
  { level: 1, name: '银卡会员', icon: '🥈', color: 'linear-gradient(135deg, #b8b8b8 0%, #d8d8d8 100%)', discount: 0.95 },
  { level: 2, name: '金卡会员', icon: '🥇', color: 'linear-gradient(135deg, #f5af19 0%, #f12711 100%)', discount: 0.92 },
  { level: 3, name: '钻石会员', icon: '💎', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', discount: 0.88 }
];

// 会员等级名称
const memberLevelName = computed(() => {
  if (!userInfo.value) return '普通会员';
  const level = memberLevels.find(l => l.level === userInfo.value.level);
  return level ? level.name : '普通会员';
});

// 会员图标
const memberIcon = computed(() => {
  if (!userInfo.value) return '👤';
  const level = memberLevels.find(l => l.level === userInfo.value.level);
  return level ? level.icon : '👤';
});

// 会员徽章颜色
const memberBadgeColor = computed(() => {
  if (!userInfo.value) return memberLevels[0].color;
  const level = memberLevels.find(l => l.level === userInfo.value.level);
  return level ? level.color : memberLevels[0].color;
});

// 基础折扣率
const baseDiscountRate = computed(() => {
  if (!userInfo.value) return 1.0;
  const level = memberLevels.find(l => l.level === userInfo.value.level);
  return level ? level.discount : 1.0;
});

// 实际折扣率（含会员日）
const discountRate = computed(() => {
  let rate = baseDiscountRate.value;
  // 会员日且有会员等级的情况下，再打88折
  if (isMemberDay.value && userInfo.value && userInfo.value.level > 0) {
    rate = rate * 0.88;
  }
  return rate;
});

// 折扣文字
const discountText = computed(() => {
  const rate = baseDiscountRate.value;
  if (rate >= 1.0) return '无折扣';
  const discount = Math.round((1 - rate) * 100);
  const discountStr = rate === 0.95 ? '95折' : rate === 0.92 ? '92折' : rate === 0.88 ? '88折' : `${(rate * 10).toFixed(1)}折`;
  
  if (isMemberDay.value && userInfo.value && userInfo.value.level > 0) {
    return discountStr + ' + 会员日88折';
  }
  return discountStr;
});

// 折扣金额
const discountAmount = computed(() => {
  return totalPrice.value * (1 - discountRate.value);
});

// 最终价格
const finalPrice = computed(() => {
  return totalPrice.value * discountRate.value;
});

onMounted(() => {
  loadCart();
  loadUserInfo();
});
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl) 0;
}

.empty-cart {
  text-align: center;
  padding: var(--spacing-3xl) var(--spacing-xl);
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.empty-icon {
  font-size: 80px;
  margin-bottom: var(--spacing-lg);
  opacity: 0.6;
}

.empty-cart h3 {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-2xl);
  color: var(--text-primary);
}

.empty-cart p {
  margin: 0 0 var(--spacing-xl);
  color: var(--text-secondary);
}

.cart-layout {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: var(--spacing-xl);
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-base);
}

.cart-item-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  transition: all var(--transition-base);
}

.cart-item-card:hover {
  box-shadow: var(--shadow-md);
}

.item-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.item-info {
  flex: 1;
}

.item-name {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
}

.item-price {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
}

.item-quantity {
  width: 120px;
}

.item-total {
  width: 100px;
  text-align: right;
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.item-remove {
  margin-left: var(--spacing-sm);
}

.checkout-sidebar {
  position: sticky;
  top: var(--spacing-xl);
  height: fit-content;
}

.checkout-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-xl);
}

.checkout-card h3 {
  margin: 0 0 var(--spacing-lg);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}

.price-detail {
  margin-bottom: var(--spacing-xl);
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: var(--spacing-sm) 0;
  font-size: var(--font-size-base);
  color: var(--text-regular);
}

.total-row {
  padding-top: var(--spacing-base);
  margin-top: var(--spacing-base);
  border-top: 2px solid var(--border-lighter);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
}

.total-price {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--danger-color);
}

.checkout-btn {
  width: 100%;
  height: 48px;
  font-size: var(--font-size-lg);
}

/* 会员信息 */
.member-info {
  background: var(--bg-page);
  border-radius: var(--radius-md);
  padding: var(--spacing-base);
  margin-bottom: var(--spacing-lg);
}

.member-badge {
  padding: var(--spacing-sm) var(--spacing-base);
  border-radius: var(--radius-sm);
  color: white;
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  margin-bottom: var(--spacing-sm);
}

.member-icon {
  font-size: 20px;
}

.member-name {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
}

.member-discount {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  color: var(--warning-color);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
}

.member-day-tip {
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  color: var(--text-primary);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-sm);
  font-size: var(--font-size-xs);
  margin-top: var(--spacing-xs);
  text-align: center;
  font-weight: var(--font-weight-medium);
}

.discount-row {
  color: var(--warning-color);
}

.discount-amount {
  color: var(--warning-color);
  font-weight: var(--font-weight-bold);
}

.save-tip {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  text-align: center;
  margin-top: var(--spacing-base);
  font-weight: var(--font-weight-medium);
}

@media (max-width: 992px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }
  
  .checkout-sidebar {
    position: static;
  }
}

@media (max-width: 768px) {
  .cart-item-card {
    flex-wrap: wrap;
  }
  
  .item-image {
    width: 80px;
    height: 80px;
  }
  
  .item-quantity,
  .item-total {
    width: auto;
  }
}
</style>
