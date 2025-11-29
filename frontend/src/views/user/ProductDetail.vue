<template>
  <div class="page">
    <el-card v-if="product">
      <el-row :gutter="16">
        <el-col :span="8">
          <div class="img-box">
            <img :src="product.imageUrl || defaultImg" alt="" />
          </div>
        </el-col>
        <el-col :span="16">
          <h2>{{ product.name }}</h2>
          <p class="price">￥{{ product.price }}</p>
          <p>库存：{{ product.stock }}</p>
          <p>销量：{{ product.sales }}</p>
          <p class="desc">{{ product.description }}</p>
          <el-input-number v-model="quantity" :min="1" :max="product.stock" />
          <el-button type="primary" style="margin-left: 12px" @click="addToCart">加入购物车</el-button>
        </el-col>
      </el-row>
    </el-card>
    <el-skeleton v-else animated :rows="4" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { apiProductDetail, apiCartAdd } from '../../api/index.js';

const route = useRoute();

const product = ref(null);
const quantity = ref(1);
const defaultImg = 'https://via.placeholder.com/300x200?text=Snack';

const loadDetail = async () => {
  const res = await apiProductDetail(route.params.id);
  product.value = res.data.data;
};

const addToCart = async () => {
  if (!product.value) return;
  await apiCartAdd({ productId: product.value.id, quantity: quantity.value });
  ElMessage.success('已加入购物车');
};

onMounted(() => {
  loadDetail();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.img-box {
  width: 100%;
  border: 1px solid #eee;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
}

.img-box img {
  max-width: 100%;
}

.price {
  color: #f56c6c;
  font-size: 20px;
}

.desc {
  margin: 12px 0;
}
</style>
