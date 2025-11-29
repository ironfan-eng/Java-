<template>
  <div class="order-page">
    <div class="page-container">
      <h1 class="page-title">
        <el-icon><Document /></el-icon>
        我的订单
      </h1>

      <el-alert
        v-if="payError"
        type="error"
        :closable="true"
        show-icon
        :title="payError"
        @close="payError = ''"
        style="margin-bottom: 16px;"
      />

      <div v-if="!orders.length" class="empty-state">
        <div class="empty-icon">📦</div>
        <h3>还没有订单</h3>
        <p>快去挑选心仪的商品吧</p>
        <el-button type="primary" size="large" @click="$router.push('/')">
          <el-icon><ShoppingBag /></el-icon>
          去购物
        </el-button>
      </div>

      <div v-else class="order-list">
        <div v-for="order in orders" :key="order.id" class="order-card-modern">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <el-tag :type="getStatusType(order.status)">{{ statusText(order.status) }}</el-tag>
          </div>

          <div class="order-content">
            <div class="order-time">创建时间：{{ order.createTime }}</div>
          </div>

          <div class="order-footer">
            <div class="order-price">
              合计：<span class="price">￥{{ order.totalPrice }}</span>
            </div>
            <div class="order-actions">
              <el-button size="small" @click="viewDetail(order)">查看详情</el-button>
              <el-button v-if="order.status === 0" type="primary" size="small" @click="pay(order)">
                去支付
              </el-button>
              <el-button
                v-if="order.status === 1 || order.status === 2"
                type="warning"
                size="small"
                @click="requestRefund(order)"
              >
                申请退款
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Document, ShoppingBag } from '@element-plus/icons-vue';
import { apiOrders, apiPayOrder, apiOrderRefund } from '../../api/index.js';

const router = useRouter();
const orders = ref([]);
const payError = ref('');

const loadOrders = async () => {
  const res = await apiOrders();
  orders.value = res.data.data || [];
};

const statusText = (s) => {
  switch (s) {
    case 0: return '待付款';
    case 1: return '已付款';
    case 2: return '已发货';
    case 3: return '已完成';
    case 4: return '退款中';
    case 5: return '已退款';
    default: return '';
  }
};

const getStatusType = (s) => {
  switch (s) {
    case 0: return 'warning';
    case 1: return 'success';
    case 2: return 'primary';
    case 3: return 'info';
    case 4: return 'warning';
    case 5: return 'danger';
    default: return '';
  }
};

const viewDetail = (row) => {
  router.push({ name: 'OrderConfirm', query: { orderId: row.id } });
};

const pay = async (row) => {
  try {
    const res = await apiPayOrder(row.id, 1);
    const body = res?.data;
    if (!body || body.code !== 0) {
      const msg = (body && body.msg) || '支付失败';
      payError.value = msg;
      return;
    }
    ElMessage.success('支付成功');
    // 前端立即更新当前行状态为已付款，隐藏“支付”按钮
    row.status = 1;
    payError.value = '';
    loadOrders();
  } catch (e) {
    const msg =
      e?.response?.data?.msg || (e && e.message) || '支付失败';
    payError.value = msg;
  }
};

const requestRefund = async (row) => {
  await apiOrderRefund(row.id);
  ElMessage.success('已提交退款申请');
  loadOrders();
};

onMounted(() => {
  loadOrders();
});
</script>

<style scoped>
.order-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl) 0;
}

.empty-state {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--spacing-3xl);
  text-align: center;
  box-shadow: var(--shadow-base);
}

.empty-icon {
  font-size: 80px;
  margin-bottom: var(--spacing-base);
  opacity: 0.6;
}

.empty-state h3 {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-2xl);
}

.empty-state p {
  margin: 0 0 var(--spacing-xl);
  color: var(--text-secondary);
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-base);
}

.order-no {
  font-size: var(--font-size-base);
  color: var(--text-regular);
}

.order-time {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  padding: var(--spacing-base) 0;
}

.order-price {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
}

.price {
  font-size: var(--font-size-2xl);
  color: var(--danger-color);
  font-weight: var(--font-weight-bold);
}

.order-actions {
  display: flex;
  gap: var(--spacing-sm);
}
</style>
