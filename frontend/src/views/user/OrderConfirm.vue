<template>
  <div class="page">
    <el-card v-if="order">
      <h2 style="margin-bottom: 16px">{{ titleText }}</h2>
      <el-alert
        v-if="payError"
        type="error"
        :closable="false"
        show-icon
        :title="payError"
        style="margin-bottom: 12px"
      />
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="原价">￥{{ order.originPrice }}</el-descriptions-item>
        <el-descriptions-item label="应付金额">￥{{ order.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(order.status) }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <span v-if="order.status === 0">未支付</span>
          <span v-else-if="order.payType === 1">支付宝</span>
          <span v-else-if="order.payType === 2">微信</span>
          <span v-else-if="order.payType === 3">积分兑换</span>
          <span v-else>-</span>
        </el-descriptions-item>
      </el-descriptions>

      <h3 style="margin: 16px 0 8px">商品列表</h3>
      <el-table :data="items" border>
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="priceAtTime" label="单价" width="120">
          <template #default="scope">￥{{ scope.row.priceAtTime }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
      </el-table>

      <div class="pay-row" v-if="order && order.status === 0">
        <span>选择支付方式：</span>
        <el-radio-group v-model="payType">
          <el-radio :label="1">模拟支付宝</el-radio>
          <el-radio :label="2">模拟微信</el-radio>
        </el-radio-group>
        <el-button type="primary" :loading="paying" @click="pay">立即支付</el-button>
      </div>
    </el-card>
    <el-empty v-else description="暂无订单信息" />
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiOrderDetail, apiPayOrder } from '../../api/index.js';

const route = useRoute();
const router = useRouter();

const order = ref(null);
const items = ref([]);
const payType = ref(1);
const paying = ref(false);
const payError = ref('');

const titleText = computed(() => {
  if (!order.value) return '订单详情';
  return order.value.status === 0 ? '确认订单' : '订单详情';
});

const loadDetail = async () => {
  const orderId = route.query.orderId;
  if (!orderId) {
    router.push('/cart');
    return;
  }
  const res = await apiOrderDetail(orderId);
  const data = res.data.data || {};
  order.value = data.order;
  items.value = data.items || [];
};

const pay = async () => {
  if (!order.value || order.value.status !== 0) return;
  paying.value = true;
  try {
    const res = await apiPayOrder(order.value.id, payType.value);
    const body = res?.data;
    if (!body || body.code !== 0) {
      const msg = (body && body.msg) || '支付失败';
      payError.value = msg;
      return;
    }
    ElMessage.success('支付成功');
    // 更新本地状态为已付款，防止继续显示支付区域
    order.value.status = 1;
    payError.value = '';
    router.push('/orders');
  } catch (e) {
    const msg =
      e?.response?.data?.msg || (e && e.message) || '支付失败';
    payError.value = msg;
  } finally {
    paying.value = false;
  }
};

const statusText = (s) => {
  switch (s) {
    case 0:
      return '待付款';
    case 1:
      return '已付款';
    case 2:
      return '已发货';
    case 3:
      return '已完成';
    case 4:
      return '退款中';
    case 5:
      return '已退款';
    default:
      return '';
  }
};

onMounted(() => {
  loadDetail();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.pay-row {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
