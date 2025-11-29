<template>
  <div class="admin-page">
    <div class="header">
      <h2>秒杀商品管理</h2>
      <el-button type="primary" @click="showCreateDialog">新增秒杀商品</el-button>
    </div>

    <el-table :data="flashSales" stripe>
      <el-table-column prop="flashSaleId" label="ID" width="80" />
      <el-table-column label="商品信息" width="300">
        <template #default="scope">
          <div style="display: flex; align-items: center; gap: 12px;">
            <img 
              v-if="scope.row.imageUrl" 
              :src="scope.row.imageUrl" 
              alt="" 
              style="width: 60px; height: 60px; object-fit: cover; border-radius: 4px;"
            />
            <div>
              <div style="font-weight: 500;">{{ scope.row.productName }}</div>
              <div style="font-size: 12px; color: #909399;">ID: {{ scope.row.productId }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="150">
        <template #default="scope">
          <div>
            <div style="color: #F56C6C; font-weight: 500;">秒杀价: ￥{{ scope.row.salePrice }}</div>
            <div style="font-size: 12px; color: #909399; text-decoration: line-through;">
              原价: ￥{{ scope.row.originalPrice }}
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="时间段" width="200">
        <template #default="scope">
          <div style="font-size: 13px;">
            <div>{{ formatTime(scope.row.startTime) }}</div>
            <div>至</div>
            <div>{{ formatTime(scope.row.endTime) }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button 
            v-if="scope.row.status !== 1"
            type="success" 
            size="small" 
            @click="enableFlashSale(scope.row.flashSaleId)"
          >
            上架
          </el-button>
          <el-button 
            v-if="scope.row.status === 1"
            type="warning" 
            size="small" 
            @click="disableFlashSale(scope.row.flashSaleId)"
          >
            下架
          </el-button>
          <el-button 
            type="danger" 
            size="small" 
            @click="deleteFlashSale(scope.row.flashSaleId)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 创建秒杀商品对话框 -->
    <el-dialog v-model="dialogVisible" title="新增秒杀商品" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="选择商品">
          <el-select v-model="form.productId" placeholder="请选择商品" filterable style="width: 100%;">
            <el-option
              v-for="product in products"
              :key="product.id"
              :label="`${product.name} (ID: ${product.id}, 原价: ￥${product.price})`"
              :value="product.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="秒杀价格">
          <el-input-number v-model="form.salePrice" :min="0.01" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="秒杀库存">
          <el-input-number v-model="form.stock" :min="1" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">未开始</el-radio>
            <el-radio :label="1">进行中</el-radio>
            <el-radio :label="2">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createFlashSale">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  apiAdminFlashSales,
  apiAdminCreateFlashSale,
  apiAdminEnableFlashSale,
  apiAdminDisableFlashSale,
  apiAdminDeleteFlashSale,
  apiAdminProducts
} from '../../api/index.js';

const flashSales = ref([]);
const products = ref([]);
const dialogVisible = ref(false);
const form = ref({
  productId: null,
  salePrice: 0,
  stock: 1,
  startTime: null,
  endTime: null,
  status: 1
});

const loadFlashSales = async () => {
  try {
    const res = await apiAdminFlashSales();
    flashSales.value = res.data.data || [];
    console.log('秒杀商品数据:', flashSales.value);
  } catch (error) {
    console.error('加载秒杀商品失败:', error);
    ElMessage.error('加载秒杀商品失败，请查看控制台');
  }
};

const loadProducts = async () => {
  const res = await apiAdminProducts();
  products.value = res.data.data || [];
};

const showCreateDialog = () => {
  form.value = {
    productId: null,
    salePrice: 0,
    stock: 1,
    startTime: null,
    endTime: null,
    status: 1
  };
  dialogVisible.value = true;
};

const createFlashSale = async () => {
  if (!form.value.productId || !form.value.startTime || !form.value.endTime) {
    ElMessage.warning('请填写完整信息');
    return;
  }

  await apiAdminCreateFlashSale(form.value);
  ElMessage.success('创建成功');
  dialogVisible.value = false;
  loadFlashSales();
};

const enableFlashSale = async (id) => {
  await apiAdminEnableFlashSale(id);
  ElMessage.success('上架成功');
  loadFlashSales();
};

const disableFlashSale = async (id) => {
  await apiAdminDisableFlashSale(id);
  ElMessage.success('下架成功');
  loadFlashSales();
};

const deleteFlashSale = async (id) => {
  await ElMessageBox.confirm('确定删除该秒杀商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  });
  
  await apiAdminDeleteFlashSale(id);
  ElMessage.success('删除成功');
  loadFlashSales();
};

const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'info';
    case 1: return 'success';
    case 2: return 'warning';
    default: return 'info';
  }
};

const getStatusText = (status) => {
  switch (status) {
    case 0: return '未开始';
    case 1: return '进行中';
    case 2: return '已结束';
    default: return '未知';
  }
};

onMounted(() => {
  loadFlashSales();
  loadProducts();
});
</script>

<style scoped>
.admin-page {
  padding: 16px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
