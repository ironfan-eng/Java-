<template>
  <div class="admin-page">
    <div class="header">
      <h2>积分商城商品管理</h2>
      <el-button type="primary" @click="showCreateDialog">新增商品</el-button>
    </div>

    <el-table :data="products" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="商品信息" width="350">
        <template #default="scope">
          <div style="display: flex; align-items: center; gap: 12px;">
            <img 
              v-if="scope.row.imageUrl" 
              :src="scope.row.imageUrl" 
              alt="" 
              style="width: 80px; height: 80px; object-fit: cover; border-radius: 4px;"
            />
            <div>
              <div style="font-weight: 500; margin-bottom: 4px;">{{ scope.row.name }}</div>
              <div style="font-size: 12px; color: #909399;">{{ scope.row.description }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="requiredIntegral" label="所需积分" width="120">
        <template #default="scope">
          <span style="color: #F56C6C; font-weight: 500;">{{ scope.row.requiredIntegral }} 积分</span>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="editProduct(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteProduct(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 创建/编辑商品对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" placeholder="输入商品名称" />
        </el-form-item>
        
        <el-form-item label="商品描述">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="输入商品描述"
          />
        </el-form-item>
        
        <el-form-item label="所需积分">
          <el-input-number v-model="form.requiredIntegral" :min="1" />
        </el-form-item>
        
        <el-form-item label="库存数量">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        
        <el-form-item label="商品图片">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :with-credentials="true"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="uploaded-image" />
            <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div style="margin-top: 8px; font-size: 12px; color: #909399;">
            建议尺寸：300x300像素，支持jpg/png格式，不超过2MB
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import {
  apiAdminPointsProducts,
  apiAdminCreatePointsProduct,
  apiAdminUpdatePointsProduct,
  apiAdminDeletePointsProduct
} from '../../api/index.js';

const products = ref([]);
const dialogVisible = ref(false);
const isEdit = ref(false);
const submitting = ref(false);

const form = ref({
  id: null,
  name: '',
  description: '',
  requiredIntegral: 100,
  stock: 10,
  imageUrl: ''
});

// 上传配置
const uploadUrl = 'http://localhost:8080/api/admin/points/upload';

const loadProducts = async () => {
  try {
    const res = await apiAdminPointsProducts();
    products.value = res.data.data || [];
  } catch (error) {
    console.error('加载商品失败:', error);
    ElMessage.error('加载商品失败');
  }
};

const showCreateDialog = () => {
  isEdit.value = false;
  form.value = {
    id: null,
    name: '',
    description: '',
    requiredIntegral: 100,
    stock: 10,
    imageUrl: ''
  };
  dialogVisible.value = true;
};

const editProduct = (product) => {
  isEdit.value = true;
  form.value = {
    id: product.id,
    name: product.name,
    description: product.description,
    requiredIntegral: product.requiredIntegral,
    stock: product.stock,
    imageUrl: product.imageUrl
  };
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!form.value.name || !form.value.description) {
    ElMessage.warning('请填写完整信息');
    return;
  }

  submitting.value = true;
  try {
    if (isEdit.value) {
      await apiAdminUpdatePointsProduct(form.value.id, form.value);
      ElMessage.success('更新成功');
    } else {
      await apiAdminCreatePointsProduct(form.value);
      ElMessage.success('创建成功');
    }
    dialogVisible.value = false;
    loadProducts();
  } catch (error) {
    console.error('操作失败:', error);
  } finally {
    submitting.value = false;
  }
};

const deleteProduct = async (id) => {
  await ElMessageBox.confirm('确定删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  });
  
  try {
    await apiAdminDeletePointsProduct(id);
    ElMessage.success('删除成功');
    loadProducts();
  } catch (error) {
    console.error('删除失败:', error);
  }
};

// 图片上传相关
const beforeUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!');
    return false;
  }
  return true;
};

const handleUploadSuccess = (response) => {
  if (response.code === 0) {
    form.value.imageUrl = response.data;
    ElMessage.success('图片上传成功');
  } else {
    ElMessage.error(response.msg || '图片上传失败');
  }
};

const handleUploadError = (error) => {
  console.error('上传失败:', error);
  ElMessage.error('图片上传失败');
};

onMounted(() => {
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

.image-uploader {
  width: 150px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.image-uploader:hover {
  border-color: #409eff;
}

.image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.uploaded-image {
  width: 150px;
  height: 150px;
  display: block;
  object-fit: cover;
}
</style>
