<template>
  <div class="dashboard-page">
    <h2 class="page-title">
      <el-icon><Odometer /></el-icon>
      数据概览
    </h2>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
          <el-icon color="white" :size="32"><ShoppingBag /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-label">商品总数</div>
          <div class="stat-value">{{ stats.productCount || 0 }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
          <el-icon color="white" :size="32"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-label">订单总数</div>
          <div class="stat-value">{{ stats.orderCount || 0 }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
          <el-icon color="white" :size="32"><UserFilled /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-label">用户总数</div>
          <div class="stat-value">{{ stats.userCount || 0 }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);">
          <el-icon color="white" :size="32"><Money /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-label">总销售额</div>
          <div class="stat-value">￥{{ stats.totalSales || 0 }}</div>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="chart-header">
          <h3>📈 最近日销售额</h3>
        </div>
        <div ref="salesRef" class="chart"></div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3>🔥 热销商品</h3>
        </div>
        <div ref="hotRef" class="chart"></div>
      </div>
    </div>

    <div class="chart-card" style="margin-top: 16px;">
      <div class="chart-header">
        <h3>👥 用户增长趋势</h3>
      </div>
      <div ref="userRef" class="chart"></div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue';
import * as echarts from 'echarts';
import { Odometer, ShoppingBag, Document, UserFilled, Money } from '@element-plus/icons-vue';
import { apiStatDailySales, apiStatHotProducts, apiStatUserGrowth } from '../../api/index.js';

const stats = ref({
  productCount: 0,
  orderCount: 0,
  userCount: 0,
  totalSales: 0
});

const salesRef = ref();
const hotRef = ref();
const userRef = ref();

let salesChart;
let hotChart;
let userChart;

const initCharts = (salesData, hotData, userData) => {
  if (salesRef.value && !salesChart) {
    salesChart = echarts.init(salesRef.value);
  }
  if (hotRef.value && !hotChart) {
    hotChart = echarts.init(hotRef.value);
  }
  if (userRef.value && !userChart) {
    userChart = echarts.init(userRef.value);
  }

  if (salesChart) {
    const x = salesData.map((d) => d.day);
    const amount = salesData.map((d) => d.totalAmount);
    const count = salesData.map((d) => d.orderCount);
    salesChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['销售额', '订单数'] },
      xAxis: { type: 'category', data: x },
      yAxis: { type: 'value' },
      series: [
        { name: '销售额', type: 'line', data: amount },
        { name: '订单数', type: 'bar', data: count }
      ]
    });
  }

  if (hotChart) {
    const x = hotData.map((p) => p.name);
    const s = hotData.map((p) => p.sales);
    hotChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: x },
      yAxis: { type: 'value' },
      series: [{ name: '销量', type: 'bar', data: s }]
    });
  }

  if (userChart) {
    const x = userData.map((d) => d.day);
    const v = userData.map((d) => d.newUsers);
    userChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: x },
      yAxis: { type: 'value' },
      series: [{ name: '新增用户', type: 'line', data: v }]
    });
  }
};

const loadStat = async () => {
  try {
    const [salesRes, hotRes, userRes] = await Promise.all([
      apiStatDailySales({ days: 7 }),
      apiStatHotProducts({ limit: 5 }),
      apiStatUserGrowth({ days: 7 })
    ]);
    const salesData = salesRes.data.data || [];
    const hotData = hotRes.data.data || [];
    const userData = userRes.data.data || [];
    
    // 模拟统计数据
    stats.value = {
      productCount: hotData.length * 10 || 50,
      orderCount: salesData.reduce((sum, d) => sum + (d.orderCount || 0), 0) || 100,
      userCount: userData.reduce((sum, d) => sum + (d.newUsers || 0), 0) || 200,
      totalSales: salesData.reduce((sum, d) => sum + (d.totalAmount || 0), 0).toFixed(2) || 5000
    };
    
    initCharts(salesData, hotData, userData);
  } catch (e) {
    console.error('Failed to load stats', e);
  }
};

const handleResize = () => {
  salesChart && salesChart.resize();
  hotChart && hotChart.resize();
  userChart && userChart.resize();
};

onMounted(() => {
  loadStat();
  window.addEventListener('resize', handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize);
  salesChart && salesChart.dispose();
  hotChart && hotChart.dispose();
  userChart && userChart.dispose();
});
</script>

<style scoped>
.dashboard-page {
  padding: var(--spacing-base);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-xl);
  margin: var(--spacing-xl) 0;
}

.stat-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-xl);
  display: flex;
  gap: var(--spacing-lg);
  align-items: center;
  transition: all var(--transition-base);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xs);
}

.stat-value {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-base);
}

.chart-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-xl);
  transition: all var(--transition-base);
}

.chart-card:hover {
  box-shadow: var(--shadow-md);
}

.chart-header {
  margin-bottom: var(--spacing-lg);
}

.chart-header h3 {
  margin: 0;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}

.chart {
  width: 100%;
  height: 300px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
