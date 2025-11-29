<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按名称搜索商品"
          clearable
          class="search-input"
        />
        <el-button type="primary" @click="openAdd">新增商品</el-button>
      </div>

      <el-table :data="filteredList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">￥{{ scope.row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isOnSale === 1 ? 'success' : 'info'">
              {{ scope.row.isOnSale === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="categoryId" label="分类" min-width="120">
          <template #default="scope">
            {{ categoryName(scope.row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button type="text" @click="openEdit(scope.row)">编辑</el-button>
            <el-button
              type="text"
              @click="toggleSale(scope.row)"
            >{{ scope.row.isOnSale === 1 ? '下架' : '上架' }}</el-button>
            <el-button type="text" @click="remove(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :step="0.1" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" filterable style="width: 100%">
            <el-option
              v-for="c in categories"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            :action="uploadAction"
            name="file"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
          >
            <el-button type="primary">选择图片</el-button>
          </el-upload>
          <div v-if="form.imageUrl" class="image-preview">
            <img :src="form.imageUrl" alt="商品图片" />
          </div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="form.isOnSale"
            :active-value="1"
            :inactive-value="0"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  apiAdminProducts,
  apiAdminCreateProduct,
  apiAdminUpdateProduct,
  apiAdminDeleteProduct,
  apiAdminOnSale,
  apiAdminOffSale,
  apiAdminCategories
} from '../../api/index.js';

const list = ref([]);
const categories = ref([]);
const loading = ref(false);
const keyword = ref('');

const dialogVisible = ref(false);
const saving = ref(false);
const formRef = ref();
const form = ref({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  imageUrl: '',
  description: '',
  categoryId: null,
  isOnSale: 1
});

const uploadAction = '/api/admin/upload/image';

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
};

const loadProducts = async () => {
  loading.value = true;
  try {
    const res = await apiAdminProducts();
    list.value = res.data.data || [];
  } finally {
    loading.value = false;
  }
};

const loadCategories = async () => {
  const res = await apiAdminCategories();
  categories.value = res.data.data || [];
};

const filteredList = computed(() => {
  if (!keyword.value) return list.value;
  return list.value.filter((p) => p.name && p.name.includes(keyword.value));
});

const categoryName = (id) => {
  const c = categories.value.find((x) => x.id === id);
  return c ? c.name : '';
};

const openAdd = () => {
  form.value = {
    id: null,
    name: '',
    price: 0,
    stock: 0,
    imageUrl: '',
    description: '',
    categoryId: null,
    isOnSale: 1
  };
  dialogVisible.value = true;
};

const openEdit = (row) => {
  form.value = { ...row };
  dialogVisible.value = true;
};

const handleUploadSuccess = (response) => {
  if (response && response.code === 0) {
    form.value.imageUrl = response.data;
    ElMessage.success('上传成功');
  } else {
    ElMessage.error(response?.msg || '上传失败');
  }
};

const handleUploadError = () => {
  ElMessage.error('上传失败');
};

const save = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    saving.value = true;
    try {
      const payload = { ...form.value };
      if (payload.id) {
        await apiAdminUpdateProduct(payload.id, payload);
        ElMessage.success('修改成功');
      } else {
        await apiAdminCreateProduct(payload);
        ElMessage.success('新增成功');
      }
      dialogVisible.value = false;
      loadProducts();
    } finally {
      saving.value = false;
    }
  });
};

const toggleSale = async (row) => {
  if (row.isOnSale === 1) {
    await apiAdminOffSale(row.id);
    ElMessage.success('已下架');
  } else {
    await apiAdminOnSale(row.id);
    ElMessage.success('已上架');
  }
  loadProducts();
};

const remove = async (row) => {
  ElMessageBox.confirm(`确认删除商品「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await apiAdminDeleteProduct(row.id);
      ElMessage.success('已删除');
      loadProducts();
    })
    .catch(() => {});
};

onMounted(() => {
  loadProducts();
  loadCategories();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.search-input {
  max-width: 260px;
}

.image-preview {
  margin-left: 16px;
}

.image-preview img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
}
</style>
