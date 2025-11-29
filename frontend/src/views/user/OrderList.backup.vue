<template>
  <div class="page">
    <el-card>
      <h2 style="margin-bottom: 16px">我的订单</h2>
      <el-alert
        v-if="payError"
        type="error"
        :closable="false"
        show-icon
        :title="payError"
        style="margin-bottom: 12px"
      />
      <el-table :data="orders" border>
        <el-table-column prop="orderNo" label="订单号" min-width="200" />
        <el-table-column prop="totalPrice" label="金额" width="120">
          <template #default="scope">￥{{ scope.row.totalPrice }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">{{ statusText(scope.row.status) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.status === 0"
              type="text"
              @click="pay(scope.row)"
            >支付</el-button>
            <el-button
              v-if="scope.row.status === 1 || scope.row.status === 2"
              type="text"
              @click="requestRefund(scope.row)"
            >申请退款</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!orders.length" description="暂无订单" />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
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
.page {
  padding: 16px;
}
</style>
