<template>
  <div class="member-level-info">
    <h3 class="info-title">
      <el-icon><TrophyBase /></el-icon>
      会员等级权益
    </h3>
    
    <div class="level-cards">
      <div 
        v-for="level in levels" 
        :key="level.value"
        class="level-card"
        :class="{ active: currentLevel === level.value }"
      >
        <div class="level-badge" :style="{ background: level.color }">
          <span class="level-icon">{{ level.icon }}</span>
          <span class="level-name">{{ level.name }}</span>
        </div>
        
        <div class="level-details">
          <div class="detail-item">
            <span class="label">累计消费</span>
            <span class="value">{{ level.requirement }}</span>
          </div>
          <div class="detail-item discount">
            <span class="label">享受折扣</span>
            <span class="value highlight">{{ level.discount }}</span>
          </div>
          <div class="detail-item">
            <span class="label">节省</span>
            <span class="value">{{ level.save }}</span>
          </div>
        </div>
        
        <div v-if="currentLevel === level.value" class="current-badge">
          ✨ 当前等级
        </div>
      </div>
    </div>
    
    <div class="member-day-notice">
      <div class="notice-icon">🎉</div>
      <div class="notice-content">
        <h4>会员日特权</h4>
        <p>每月<strong>8日</strong>是会员日，所有会员（银卡/金卡/钻石）在当天购物可享受<strong>折上折88折</strong>！</p>
      </div>
    </div>
    
    <div v-if="showProgress && nextLevel" class="upgrade-progress">
      <div class="progress-header">
        <span>距离 {{ nextLevel.name }} 还差</span>
        <span class="need-amount">￥{{ needAmount }}</span>
      </div>
      <el-progress 
        :percentage="progressPercentage" 
        :color="progressColor"
        :stroke-width="12"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { TrophyBase } from '@element-plus/icons-vue';

const props = defineProps({
  currentLevel: {
    type: Number,
    default: 0
  },
  totalConsumption: {
    type: Number,
    default: 0
  },
  showProgress: {
    type: Boolean,
    default: true
  }
});

const levels = [
  {
    value: 0,
    name: '普通会员',
    icon: '👤',
    color: 'linear-gradient(135deg, #a8b5c8 0%, #c9d6e8 100%)',
    requirement: '0-499元',
    discount: '无折扣',
    save: '0%'
  },
  {
    value: 1,
    name: '银卡会员',
    icon: '🥈',
    color: 'linear-gradient(135deg, #b8b8b8 0%, #d8d8d8 100%)',
    requirement: '500-999元',
    discount: '95折',
    save: '5%'
  },
  {
    value: 2,
    name: '金卡会员',
    icon: '🥇',
    color: 'linear-gradient(135deg, #f5af19 0%, #f12711 100%)',
    requirement: '1000-2999元',
    discount: '92折',
    save: '8%'
  },
  {
    value: 3,
    name: '钻石会员',
    icon: '💎',
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    requirement: '3000元以上',
    discount: '88折',
    save: '12%'
  }
];

const nextLevel = computed(() => {
  if (props.currentLevel >= 3) return null;
  return levels[props.currentLevel + 1];
});

const needAmount = computed(() => {
  const thresholds = [500, 1000, 3000];
  if (props.currentLevel >= 3) return 0;
  const nextThreshold = thresholds[props.currentLevel];
  return Math.max(0, nextThreshold - props.totalConsumption).toFixed(2);
});

const progressPercentage = computed(() => {
  const thresholds = [0, 500, 1000, 3000];
  if (props.currentLevel >= 3) return 100;
  
  const currentThreshold = thresholds[props.currentLevel];
  const nextThreshold = thresholds[props.currentLevel + 1];
  const range = nextThreshold - currentThreshold;
  const current = props.totalConsumption - currentThreshold;
  
  return Math.min(100, Math.max(0, (current / range) * 100));
});

const progressColor = computed(() => {
  const colors = ['#a8b5c8', '#b8b8b8', '#f5af19', '#667eea'];
  return colors[props.currentLevel];
});
</script>

<style scoped>
.member-level-info {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-base);
}

.info-title {
  margin: 0 0 var(--spacing-xl);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.level-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.level-card {
  background: white;
  border: 2px solid var(--border-lighter);
  border-radius: var(--radius-md);
  padding: var(--spacing-lg);
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.level-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.level-card.active {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px var(--primary-lighter);
}

.level-badge {
  padding: var(--spacing-base);
  border-radius: var(--radius-sm);
  text-align: center;
  margin-bottom: var(--spacing-base);
  color: white;
}

.level-icon {
  font-size: 32px;
  display: block;
  margin-bottom: var(--spacing-xs);
}

.level-name {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
}

.level-details {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-xs) 0;
}

.detail-item .label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.detail-item .value {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
}

.detail-item.discount .value.highlight {
  color: var(--danger-color);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
}

.current-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: var(--primary-color);
  color: white;
  font-size: var(--font-size-xs);
  padding: 4px 8px;
  border-radius: var(--radius-round);
  font-weight: var(--font-weight-medium);
}

.member-day-notice {
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  border-radius: var(--radius-md);
  padding: var(--spacing-lg);
  display: flex;
  gap: var(--spacing-base);
  margin-bottom: var(--spacing-xl);
}

.notice-icon {
  font-size: 40px;
  flex-shrink: 0;
}

.notice-content h4 {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-lg);
  color: var(--text-primary);
}

.notice-content p {
  margin: 0;
  font-size: var(--font-size-base);
  color: var(--text-regular);
  line-height: 1.6;
}

.notice-content strong {
  color: var(--danger-color);
  font-weight: var(--font-weight-bold);
}

.upgrade-progress {
  background: var(--bg-page);
  border-radius: var(--radius-md);
  padding: var(--spacing-lg);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-base);
  font-size: var(--font-size-base);
  color: var(--text-regular);
}

.need-amount {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--primary-color);
}

@media (max-width: 768px) {
  .level-cards {
    grid-template-columns: 1fr;
  }
}
</style>
