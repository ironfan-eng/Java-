<template>
  <div class="page">
    <el-card>
      <h2 style="margin-bottom: 16px">用户管理</h2>
      <el-table :data="users" border v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="余额" width="100">
          <template #default="scope">￥{{ scope.row.balance }}</template>
        </el-table-column>
        <el-table-column label="累计消费" width="120">
          <template #default="scope">￥{{ scope.row.totalConsumption }}</template>
        </el-table-column>
        <el-table-column label="等级" width="120">
          <template #default="scope">{{ levelText(scope.row.level) }}</template>
        </el-table-column>
        <el-table-column prop="integral" label="积分" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="180" />
        <el-table-column label="操作" width="320">
          <template #default="scope">
            <el-button type="text" @click="toggleStatus(scope.row)">
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="text" @click="showLogs(scope.row)">积分流水</el-button>
            <el-button type="text" @click="openRecharge(scope.row)">充值余额</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="logVisible" title="积分流水" width="600px">
      <el-table :data="logs" border size="small">
        <el-table-column prop="changeAmount" label="变动" width="100">
          <template #default="scope">
            <span :style="{ color: scope.row.changeAmount >= 0 ? '#67C23A' : '#F56C6C' }">
              {{ scope.row.changeAmount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="currentTotal" label="当前积分" width="120" />
        <el-table-column prop="reason" label="原因" min-width="160" />
        <el-table-column prop="createTime" label="时间" min-width="180" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="rechargeVisible" title="充值余额" width="400px">
      <div v-if="currentUser">
        <p style="margin-bottom: 8px;">
          用户：{{ currentUser.username }}（当前余额：￥{{ currentUser.balance }}）
        </p>
        <el-input-number
          v-model="rechargeAmount"
          :min="0.01"
          :step="1"
          :precision="2"
          controls-position="right"
          style="width: 100%; margin-bottom: 16px;"
          placeholder="请输入充值金额"
        />
        <div style="text-align: right;">
          <el-button @click="rechargeVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRecharge">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  apiAdminUsers,
  apiAdminDisableUser,
  apiAdminEnableUser,
  apiAdminUserIntegralLogs,
  apiAdminRechargeUserBalance
} from '../../api/index.js';

const users = ref([]);
const loading = ref(false);

const logVisible = ref(false);
const logs = ref([]);

const rechargeVisible = ref(false);
const rechargeAmount = ref(0);
const currentUser = ref(null);

const loadUsers = async () => {
  loading.value = true;
  try {
    const res = await apiAdminUsers();
    users.value = res.data.data || [];
  } finally {
    loading.value = false;
  }
};

const levelText = (level) => {
  switch (level) {
    case 1:
      return '青春会员';
    case 2:
      return '星光会员';
    default:
      return '普通会员';
  }
};

const toggleStatus = (row) => {
  const action = row.status === 1 ? '禁用' : '启用';
  ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', { type: 'warning' })
    .then(async () => {
      if (row.status === 1) {
        await apiAdminDisableUser(row.id);
      } else {
        await apiAdminEnableUser(row.id);
      }
      ElMessage.success(`${action}成功`);
      loadUsers();
    })
    .catch(() => {});
};

const showLogs = async (row) => {
  const res = await apiAdminUserIntegralLogs(row.id);
  logs.value = res.data.data || [];
  logVisible.value = true;
};

const openRecharge = (row) => {
  currentUser.value = row;
  rechargeAmount.value = 0;
  rechargeVisible.value = true;
};

const submitRecharge = async () => {
  if (!currentUser.value) return;
  if (!rechargeAmount.value || Number(rechargeAmount.value) <= 0) {
    ElMessage.warning('请输入大于0的金额');
    return;
  }
  const res = await apiAdminRechargeUserBalance(currentUser.value.id, rechargeAmount.value);
  const body = res?.data;
  if (!body || body.code !== 0) {
    ElMessage.error((body && body.msg) || '充值失败');
    return;
  }
  ElMessage.success('充值成功');
  rechargeVisible.value = false;
  await loadUsers();
};

onMounted(() => {
  loadUsers();
});
</script>

<style scoped>
.page {
  padding: 16px;
}
</style>
