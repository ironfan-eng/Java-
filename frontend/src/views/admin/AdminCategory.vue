<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openAddRoot">新增一级分类</el-button>
      </div>
      <el-tree
        v-if="treeData.length"
        :data="treeData"
        node-key="id"
        :props="{ label: 'name', children: 'children' }"
        default-expand-all
      >
        <template #default="{ data }">
          <span class="node">
            <span>{{ data.name }}</span>
            <span class="node-actions">
              <el-button type="text" size="small" @click.stop="openAddChild(data)">新增子分类</el-button>
              <el-button type="text" size="small" @click.stop="openEdit(data)">编辑</el-button>
              <el-button type="text" size="small" @click.stop="remove(data)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
      <el-empty v-else description="暂无分类" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="父级ID">
          <el-input v-model="form.parentId" disabled />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
  apiAdminCategories,
  apiAdminCreateCategory,
  apiAdminUpdateCategory,
  apiAdminDeleteCategory
} from '../../api/index.js';

const rawList = ref([]);
const dialogVisible = ref(false);
const saving = ref(false);
const formRef = ref();
const form = ref({ id: null, name: '', parentId: 0, sortOrder: 0 });

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
};

const loadCategories = async () => {
  const res = await apiAdminCategories();
  rawList.value = res.data.data || [];
};

const buildTree = (list) => {
  const map = {};
  list.forEach((c) => {
    map[c.id] = { ...c, children: [] };
  });
  const roots = [];
  list.forEach((c) => {
    const node = map[c.id];
    if (!c.parentId || c.parentId === 0) {
      roots.push(node);
    } else if (map[c.parentId]) {
      map[c.parentId].children.push(node);
    } else {
      roots.push(node);
    }
  });
  return roots;
};

const treeData = computed(() => buildTree(rawList.value));

const openAddRoot = () => {
  form.value = { id: null, name: '', parentId: 0, sortOrder: 0 };
  dialogVisible.value = true;
};

const openAddChild = (parent) => {
  form.value = { id: null, name: '', parentId: parent.id, sortOrder: 0 };
  dialogVisible.value = true;
};

const openEdit = (node) => {
  form.value = { id: node.id, name: node.name, parentId: node.parentId, sortOrder: node.sortOrder };
  dialogVisible.value = true;
};

const save = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    saving.value = true;
    try {
      const payload = { ...form.value };
      if (payload.id) {
        await apiAdminUpdateCategory(payload.id, payload);
        ElMessage.success('修改成功');
      } else {
        await apiAdminCreateCategory(payload);
        ElMessage.success('新增成功');
      }
      dialogVisible.value = false;
      loadCategories();
    } finally {
      saving.value = false;
    }
  });
};

const remove = (node) => {
  ElMessageBox.confirm(`确认删除分类「${node.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await apiAdminDeleteCategory(node.id);
      ElMessage.success('已删除');
      loadCategories();
    })
    .catch(() => {});
};

onMounted(() => {
  loadCategories();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.toolbar {
  margin-bottom: 16px;
}

.node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.node-actions {
  margin-left: 12px;
}
</style>
