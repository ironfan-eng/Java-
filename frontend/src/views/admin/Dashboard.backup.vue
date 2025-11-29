<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <h3>最近日销售额</h3>
          <div ref="salesRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <h3>热销商品</h3>
          <div ref="hotRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="24">
        <el-card>
          <h3>用户增长趋势</h3>
          <div ref="userRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue';
import * as echarts from 'echarts';
import { apiStatDailySales, apiStatHotProducts, apiStatUserGrowth } from '../../api/index.js';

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
  const [salesRes, hotRes, userRes] = await Promise.all([
    apiStatDailySales({ days: 7 }),
    apiStatHotProducts({ limit: 5 }),
    apiStatUserGrowth({ days: 7 })
  ]);
  const salesData = salesRes.data.data || [];
  const hotData = hotRes.data.data || [];
  const userData = userRes.data.data || [];
  initCharts(salesData, hotData, userData);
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
.page {
  padding: 16px;
}

.chart {
  width: 100%;
  height: 260px;
}
</style>
