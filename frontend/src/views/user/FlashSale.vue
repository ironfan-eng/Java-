<template>
  <div class="page">
    <el-card>
      <template #header>
        <div style="display: flex; align-items: center; justify-content: space-between;">
          <h2 style="margin: 0;">⚡ 每日秒杀</h2>
          <div v-if="nextSession" style="display: flex; align-items: center; gap: 8px;">
            <span style="font-size: 14px; color: #909399;">下一场：</span>
            <el-tag type="warning">{{ nextSession }}</el-tag>
          </div>
        </div>
      </template>

      <el-alert 
        v-if="!flashSales || flashSales.length === 0" 
        title="当前没有进行中的秒杀活动" 
        type="info" 
        :closable="false"
        style="margin-bottom: 16px;"
      />

      <el-row :gutter="16">
        <el-col 
          v-for="item in flashSales" 
          :key="item.flashSaleId" 
          :xs="24" :sm="12" :md="8" :lg="6"
        >
          <el-card shadow="hover" class="product-card">
            <div class="product-image">
              <img 
                :src="item.imageUrl || '/placeholder.png'" 
                :alt="item.productName"
              />
              <div class="flash-badge">秒杀中</div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ item.productName }}</h3>
              <p class="product-desc">{{ item.description }}</p>
              <div class="price-section">
                <div>
                  <span class="sale-price">￥{{ item.salePrice }}</span>
                  <span class="original-price">￥{{ item.originalPrice }}</span>
                </div>
                <el-tag type="danger" size="small" effect="dark">
                  省{{ (item.originalPrice - item.salePrice).toFixed(2) }}元
                </el-tag>
              </div>
              <div class="stock-section">
                <span style="font-size: 13px; color: #909399;">剩余：</span>
                <el-progress 
                  :percentage="Math.min(100, (item.stock / 100) * 100)" 
                  :stroke-width="8"
                  :show-text="false"
                  :color="item.stock > 20 ? '#67C23A' : '#F56C6C'"
                />
                <span style="font-size: 13px; color: #606266;">{{ item.stock }}件</span>
              </div>
              <el-button 
                type="danger" 
                size="large" 
                :disabled="item.stock === 0"
                @click="handleBuy(item)"
                style="width: 100%; margin-top: 12px;"
              >
                {{ item.stock > 0 ? '立即抢购' : '已抢光' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 购买对话框 -->
    <el-dialog 
      v-model="buyDialogVisible" 
      title="确认购买" 
      width="400px"
    >
      <div v-if="selectedProduct">
        <p style="margin-bottom: 12px;">
          <strong>{{ selectedProduct.productName }}</strong>
        </p>
        <el-form label-width="80px">
          <el-form-item label="秒杀价">
            <span style="color: #F56C6C; font-size: 18px; font-weight: 500;">
              ￥{{ selectedProduct.salePrice }}
            </span>
          </el-form-item>
          <el-form-item label="购买数量">
            <el-input-number 
              v-model="buyQuantity" 
              :min="1" 
              :max="Math.min(10, selectedProduct.stock)"
            />
          </el-form-item>
          <el-form-item label="总价">
            <span style="color: #F56C6C; font-size: 18px; font-weight: 500;">
              ￥{{ (selectedProduct.salePrice * buyQuantity).toFixed(2) }}
            </span>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="buyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="buying" @click="confirmBuy">
          确认购买
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiFlashSaleActive, apiBuyFlashSale } from '../../api/index.js';

const router = useRouter();

const flashSales = ref([]);
const buyDialogVisible = ref(false);
const selectedProduct = ref(null);
const buyQuantity = ref(1);
const buying = ref(false);
let refreshTimer = null;

const nextSession = computed(() => {
  const now = new Date();
  const hour = now.getHours();
  if (hour < 10) {
    return '10:00';
  } else if (hour < 20) {
    return '20:00';
  } else {
    return '明天 10:00';
  }
});

const loadFlashSales = async () => {
  try {
    const res = await apiFlashSaleActive();
    flashSales.value = res.data.data || [];
  } catch (error) {
    console.error('加载秒杀商品失败', error);
  }
};

const handleBuy = (product) => {
  // 检查是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再购买');
    router.push('/login');
    return;
  }
  
  selectedProduct.value = product;
  buyQuantity.value = 1;
  buyDialogVisible.value = true;
};

const confirmBuy = async () => {
  if (!selectedProduct.value) return;
  
  buying.value = true;
  try {
    const res = await apiBuyFlashSale({
      flashSaleId: selectedProduct.value.flashSaleId,
      quantity: buyQuantity.value
    });
    const orderId = res.data.data;
    ElMessage.success('订单已生成，请支付！');
    buyDialogVisible.value = false;
    // 跳转到订单确认页面
    router.push({ name: 'OrderConfirm', query: { orderId } });
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    buying.value = false;
  }
};

onMounted(() => {
  loadFlashSales();
  // 每30秒刷新一次秒杀商品列表
  refreshTimer = setInterval(loadFlashSales, 30000);
});

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer);
  }
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.product-card {
  margin-bottom: 16px;
  transition: transform 0.2s;
}

.product-card:hover {
  transform: translateY(-4px);
}

.product-image {
  position: relative;
  width: 100%;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 12px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.flash-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #F56C6C, #FF8C8C);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.4);
}

.product-info {
  padding: 0 8px;
}

.product-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 13px;
  color: #909399;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.sale-price {
  color: #F56C6C;
  font-size: 24px;
  font-weight: 600;
  margin-right: 8px;
}

.original-price {
  color: #909399;
  font-size: 14px;
  text-decoration: line-through;
}

.stock-section {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
