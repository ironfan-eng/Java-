<template>
  <div class="page">
    <el-card>
      <div class="header">
        <h2>积分兑好物</h2>
        <div v-if="user">
          当前可用积分：<span class="score">{{ user.integral }}</span>
        </div>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="积分商城" name="mall">
          <el-row :gutter="16">
            <el-col v-for="p in products" :key="p.id" :span="6" class="item">
              <el-card :body-style="{ padding: '8px' }" shadow="hover">
                <div class="img-box">
                  <img :src="p.imageUrl || defaultImg" alt="" />
                </div>
                <div class="name">{{ p.name }}</div>
                <div class="description">{{ p.description }}</div>
                <div class="points-section">
                  <span class="need">{{ p.requiredIntegral }} 积分</span>
                  <span class="stock">库存：{{ p.stock }}</span>
                </div>
                <el-button 
                  type="primary" 
                  size="small" 
                  :disabled="p.stock === 0"
                  @click="exchange(p.id)"
                  style="width: 100%;"
                >
                  {{ p.stock > 0 ? '立即兑换' : '已兑完' }}
                </el-button>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="!products.length" description="暂无积分商品" />
        </el-tab-pane>

        <el-tab-pane label="兑换记录" name="records">
          <el-table :data="exchangeOrders" stripe>
            <el-table-column prop="orderNo" label="订单号" width="180" />
            <el-table-column label="商品信息">
              <template #default="scope">
                <div style="display: flex; align-items: center; gap: 12px;">
                  <img 
                    v-if="scope.row.imageUrl" 
                    :src="scope.row.imageUrl" 
                    alt="" 
                    style="width: 50px; height: 50px; object-fit: cover; border-radius: 4px;"
                  />
                  <span>{{ scope.row.productName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="integralCost" label="花费积分" width="120">
              <template #default="scope">
                <span style="color: #F56C6C; font-weight: 500;">{{ scope.row.integralCost }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="兑换时间" width="180" />
          </el-table>
          <el-empty v-if="!exchangeOrders.length" description="暂无兑换记录" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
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
.page {
  padding: 16px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.score {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 600;
}

.item {
  margin-bottom: 12px;
}

.img-box {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 4px;
  background: #f5f7fa;
}

.img-box img {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
}

.name {
  font-size: 14px;
  font-weight: 500;
  margin: 8px 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.description {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.points-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.need {
  color: #f56c6c;
  font-weight: 600;
  font-size: 14px;
}

.stock {
  font-size: 12px;
  color: #909399;
}
</style>
