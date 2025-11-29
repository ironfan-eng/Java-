<template>
  <div class="page">
    <el-card>
      <h2 style="margin-bottom: 16px">购物车</h2>
      <el-table :data="items" border style="width: 100%">
        <el-table-column prop="productName" label="商品" min-width="180" />
        <el-table-column label="图片" width="120">
          <template #default="scope">
            <img :src="scope.row.imageUrl || defaultImg" class="thumb" />
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="100">
          <template #default="scope">￥{{ scope.row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="150">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.quantity"
              :min="1"
              :max="scope.row.stock"
              @change="(val) => onQuantityChange(scope.row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="scope">
            ￥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="text" @click="removeItem(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="footer" v-if="items.length">
        <div>合计：<span class="total">￥{{ totalPrice.toFixed(2) }}</span></div>
        <el-button type="primary" @click="checkoutOrder">去结算</el-button>
      </div>

      <el-empty v-if="!items.length" description="购物车空空如也" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiCartList, apiCartUpdate, apiCartDelete, apiCheckout } from '../../api/index.js';

const router = useRouter();
const items = ref([]);
const defaultImg = 'https://via.placeholder.com/80x60?text=Snack';

const loadCart = async () => {
  const res = await apiCartList();
  items.value = res.data.data || [];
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

onMounted(() => {
  loadCart();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.thumb {
  width: 80px;
  height: 60px;
  object-fit: cover;
}

.footer {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 16px;
}

.total {
  color: #f56c6c;
  font-size: 18px;
}
</style>
