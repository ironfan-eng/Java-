<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <h2 style="margin-bottom: 16px">个人信息</h2>
          <el-form ref="formRef" :model="form" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" />
            </el-form-item>
            <el-form-item label="头像">
              <div style="display: flex; align-items: center; gap: 12px;">
                <el-upload
                  :action="uploadAction"
                  name="file"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                >
                  <el-button type="primary">选择图片</el-button>
                </el-upload>
                <div v-if="form.avatar" style="width: 60px; height: 60px; border-radius: 50%; overflow: hidden; border: 1px solid #eee;">
                  <img
                    :src="form.avatar"
                    alt="头像"
                    style="width: 100%; height: 100%; object-fit: cover;"
                  />
                </div>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <h2 style="margin-bottom: 16px">账户信息</h2>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="余额">￥{{ user?.balance ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="累计消费">￥{{ user?.totalConsumption ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="会员等级">
              <el-tag :type="getLevelTagType(memberLevel?.currentLevel)">
                {{ memberLevel?.currentLevelName || '普通会员' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前积分">
              <div style="display: flex; align-items: center; gap: 12px;">
                <span style="font-weight: 500; color: #F56C6C; font-size: 16px;">{{ user?.integral ?? 0 }}</span>
                <el-button type="warning" size="small" @click="$router.push('/points-mall')">
                  去兑换 🎁
                </el-button>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 16px;" v-if="memberLevel">
          <h2 style="margin-bottom: 16px">
            会员权益
            <el-tag v-if="memberLevel.isMemberDay" type="danger" size="small" effect="dark" style="margin-left: 8px">
              今天是会员日！折上折88折
            </el-tag>
          </h2>
          
          <!-- 会员等级进度 -->
          <div v-if="memberLevel.currentLevel < 3" style="margin-bottom: 20px;">
            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
              <span style="font-weight: 500;">{{ memberLevel.currentLevelName }}</span>
              <span style="color: #409EFF;">{{ memberLevel.nextLevelName }}</span>
            </div>
            <el-progress 
              :percentage="Number(memberLevel.nextLevelProgress)" 
              :stroke-width="12"
              :color="getProgressColor(memberLevel.currentLevel)"
            />
            <p style="margin-top: 8px; font-size: 13px; color: #666;">
              再消费 ￥{{ (memberLevel.nextLevelAmount - memberLevel.currentConsumption).toFixed(2) }} 即可升级到{{ memberLevel.nextLevelName }}
            </p>
          </div>
          <div v-else style="margin-bottom: 20px;">
            <el-alert type="success" :closable="false" show-icon>
              <template #title>
                <span style="font-weight: 500;">🎉 恭喜您已达到最高等级！</span>
              </template>
            </el-alert>
          </div>

          <!-- 会员折扣说明 -->
          <el-divider />
          <h3 style="margin-bottom: 12px; font-size: 14px;">会员等级体系</h3>
          <el-space direction="vertical" :size="8" style="width: 100%;">
            <div class="level-item">
              <el-tag>普通会员</el-tag>
              <span>累计消费 ￥0+，无折扣</span>
            </div>
            <div class="level-item">
              <el-tag type="success">银卡会员</el-tag>
              <span>累计消费 ￥500+，享95折优惠</span>
            </div>
            <div class="level-item">
              <el-tag type="warning">金卡会员</el-tag>
              <span>累计消费 ￥1000+，享92折优惠</span>
            </div>
            <div class="level-item">
              <el-tag type="danger">钻石会员</el-tag>
              <span>累计消费 ￥3000+，享88折优惠</span>
            </div>
          </el-space>
          <el-divider />
          <p style="font-size: 13px; color: #666;">
            💎 每月8日为会员日，会员折扣基础上再享88折（折上折）<br/>
            💰 每消费1元获得1积分，
            <el-link type="warning" @click="$router.push('/points-mall')" :underline="false">
              积分可兑换商品 →
            </el-link>
          </p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { apiUserProfile, apiUpdateProfile, apiMemberLevel } from '../../api/index.js';

const formRef = ref();
const form = ref({
  username: '',
  nickname: '',
  phone: '',
  avatar: ''
});
const uploadAction = '/api/upload/image';
const user = ref(null);
const memberLevel = ref(null);
const saving = ref(false);

const getLevelTagType = (level) => {
  switch (level) {
    case 1: return 'success';
    case 2: return 'warning';
    case 3: return 'danger';
    default: return 'info';
  }
};

const getProgressColor = (level) => {
  switch (level) {
    case 0: return '#67C23A';
    case 1: return '#E6A23C';
    case 2: return '#F56C6C';
    default: return '#409EFF';
  }
};

const loadProfile = async () => {
  const res = await apiUserProfile();
  user.value = res.data.data;
  if (user.value) {
    form.value.username = user.value.username;
    form.value.nickname = user.value.nickname;
    form.value.phone = user.value.phone;
    form.value.avatar = user.value.avatar;
  }
};

const loadMemberLevel = async () => {
  try {
    const res = await apiMemberLevel();
    memberLevel.value = res.data.data;
  } catch (error) {
    console.error('加载会员等级信息失败', error);
  }
};

const saveProfile = async () => {
  saving.value = true;
  try {
    await apiUpdateProfile({
      nickname: form.value.nickname,
      phone: form.value.phone,
      avatar: form.value.avatar
    });
    ElMessage.success('保存成功');
    loadProfile();
  } finally {
    saving.value = false;
  }
};

const handleUploadSuccess = (response) => {
  if (response && response.code === 0) {
    form.value.avatar = response.data;
    ElMessage.success('上传成功');
  } else {
    ElMessage.error(response?.msg || '上传失败');
  }
};

const handleUploadError = () => {
  ElMessage.error('上传失败');
};

onMounted(() => {
  loadProfile();
  loadMemberLevel();
});
</script>

<style scoped>
.page {
  padding: 16px;
}

.level-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}

.level-item span {
  font-size: 13px;
  color: #606266;
}
</style>
