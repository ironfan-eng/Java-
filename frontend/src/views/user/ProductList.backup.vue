<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索商品关键字"
          clearable
          class="search-input"
          @keyup.enter.native="loadProducts"
        />
        <el-button type="primary" @click="loadProducts">搜索</el-button>
      </div>

      <el-row :gutter="16">
        <el-col v-for="p in products" :key="p.id" :span="6" class="product-item">
          <el-card :body-style="{ padding: '8px' }" shadow="hover">
            <div class="p-img" @click="goDetail(p.id)">
              <img :src="p.imageUrl || defaultImg" alt="" />
            </div>
            <div class="p-name" @click="goDetail(p.id)">{{ p.name }}</div>
            <div class="p-price">￥{{ p.price }}</div>
            <el-button type="primary" size="small" @click="addToCart(p.id)">加入购物车</el-button>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
      <el-skeleton v-if="loading" animated :rows="4" />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiProducts, apiCartAdd } from '../../api/index.js';

const route = useRoute();
const router = useRouter();

const products = ref([]);
const loading = ref(false);
const keyword = ref(route.query.keyword || '');
const defaultImg = 'https://via.placeholder.com/150x100?text=Snack';

const loadProducts = async () => {
  loading.value = true;
  try {
    const params = {};
    if (route.query.categoryId) params.categoryId = route.query.categoryId;
    if (keyword.value) params.keyword = keyword.value;
    const res = await apiProducts(params);
    products.value = res.data.data || [];
  } finally {
    loading.value = false;
  }
};

const goDetail = (id) => {
  router.push({ name: 'ProductDetail', params: { id } });
};

const addToCart = async (productId) => {
  try {
    await apiCartAdd({ productId, quantity: 1 });
    ElMessage.success('已加入购物车');
  } catch (e) {
    // 错误提示在拦截器中统一处理
  }
};

onMounted(() => {
  loadProducts();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.search-input {
  max-width: 260px;
  margin-right: 8px;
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
</style>
