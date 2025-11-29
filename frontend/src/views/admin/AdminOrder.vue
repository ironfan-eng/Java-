<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <el-select v-model="status" placeholder="按状态过滤" clearable style="width: 200px" @change="loadOrders">
          <el-option label="待付款" :value="0" />
          <el-option label="已付款" :value="1" />
          <el-option label="已发货" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="退款中" :value="4" />
          <el-option label="已退款" :value="5" />
        </el-select>
      </div>

      <el-table :data="orders" border v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" min-width="200" />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="totalPrice" label="金额" width="120">
          <template #default="scope">￥{{ scope.row.totalPrice }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">{{ statusText(scope.row.status) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.status === 1"
              type="text"
              @click="ship(scope.row)"
            >发货</el-button>
            <el-button
              v-if="scope.row.status === 4"
              type="text"
              @click="approveRefund(scope.row)"
            >同意退款</el-button>
            <el-button
              v-if="scope.row.status === 4"
              type="text"
              @click="rejectRefund(scope.row)"
            >驳回退款</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="720px">
      <el-descriptions v-if="detail.order" :column="2" border>
        <el-descriptions-item label="订单号">{{ detail.order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">
          {{ detail.user?.nickname || detail.user?.username }} (ID: {{ detail.user?.id }})
        </el-descriptions-item>
        <el-descriptions-item label="金额">￥{{ detail.order.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(detail.order.status) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.order.createTime }}</el-descriptions-item>
      </el-descriptions>

      <h4 style="margin: 12px 0 8px">商品明细</h4>
      <el-table :data="detail.items" border size="small">
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="priceAtTime" label="单价" width="120">
          <template #default="scope">￥{{ scope.row.priceAtTime }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  apiAdminOrders,
  apiAdminOrderDetail,
  apiAdminShipOrder,
  apiAdminApproveRefund,
  apiAdminRejectRefund
} from '../../api/index.js';

const orders = ref([]);
const loading = ref(false);
const status = ref();

const detailVisible = ref(false);
const detail = ref({ order: null, items: [], user: null });

const loadOrders = async () => {
  loading.value = true;
  try {
    const params = {};
    if (status.value !== undefined && status.value !== null && status.value !== '') {
      params.status = status.value;
    }
    const res = await apiAdminOrders(params);
    orders.value = res.data.data || [];
  } finally {
    loading.value = false;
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

const viewDetail = async (row) => {
  const res = await apiAdminOrderDetail(row.id);
  detail.value = res.data.data || { order: null, items: [], user: null };
  detailVisible.value = true;
};

const ship = async (row) => {
  await apiAdminShipOrder(row.id);
  ElMessage.success('已标记为已发货');
  loadOrders();
};

const approveRefund = async (row) => {
  ElMessageBox.confirm('确认同意该订单退款吗？', '提示', { type: 'warning' })
    .then(async () => {
      await apiAdminApproveRefund(row.id);
      ElMessage.success('已同意退款');
      loadOrders();
    })
    .catch(() => {});
};

const rejectRefund = async (row) => {
  ElMessageBox.confirm('确认驳回该订单退款申请吗？', '提示', { type: 'warning' })
    .then(async () => {
      await apiAdminRejectRefund(row.id);
      ElMessage.success('已驳回退款申请');
      loadOrders();
    })
    .catch(() => {});
};

onMounted(() => {
  loadOrders();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.toolbar {
  margin-bottom: 16px;
}
</style>
