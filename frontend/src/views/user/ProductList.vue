<template>
  <div class="product-list-page">
    <!-- 顶部导航栏 -->
    <div class="top-nav">
      <div class="page-container">
        <div class="nav-content">
          <h1 class="nav-title" @click="$router.push('/')">🍿 零食商城</h1>
          <div class="nav-search">
            <el-input
              v-model="keyword"
              size="large"
              placeholder="搜索商品名称、关键字..."
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button @click="handleSearch">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
              </template>
            </el-input>
          </div>
          <!-- <div class="nav-actions">
            <el-button @click="$router.push('/cart')">
              <el-icon><ShoppingCart /></el-icon>
              购物车
            </el-button>
            <el-button @click="$router.push('/user-center')">
              <el-icon><User /></el-icon>
              我的
            </el-button>
          </div> -->
        </div>
      </div>
    </div>

    <div class="page-container">
      <div class="main-layout">
        <!-- 左侧筛选栏 -->
        <aside class="filter-sidebar">
          <div class="filter-section">
            <h3 class="filter-title">商品分类</h3>
            <div class="filter-options">
              <div
                class="filter-option"
                :class="{ active: !selectedCategory }"
                @click="selectCategory(null)"
              >
                全部商品
              </div>
              <div
                v-for="cat in categories"
                :key="cat.id"
                class="filter-option"
                :class="{ active: selectedCategory === cat.id }"
                @click="selectCategory(cat.id)"
              >
                {{ cat.name }}
              </div>
            </div>
          </div>

          <div class="filter-section">
            <h3 class="filter-title">价格区间</h3>
            <div class="filter-options">
              <div
                class="filter-option"
                :class="{ active: !priceRange }"
                @click="selectPriceRange(null)"
              >
                不限
              </div>
              <div
                class="filter-option"
                :class="{ active: priceRange === '0-10' }"
                @click="selectPriceRange('0-10')"
              >
                0-10元
              </div>
              <div
                class="filter-option"
                :class="{ active: priceRange === '10-20' }"
                @click="selectPriceRange('10-20')"
              >
                10-20元
              </div>
              <div
                class="filter-option"
                :class="{ active: priceRange === '20-50' }"
                @click="selectPriceRange('20-50')"
              >
                20-50元
              </div>
              <div
                class="filter-option"
                :class="{ active: priceRange === '50+' }"
                @click="selectPriceRange('50+')"
              >
                50元以上
              </div>
            </div>
          </div>

          <div class="filter-section">
            <h3 class="filter-title">排序方式</h3>
            <div class="filter-options">
              <div
                class="filter-option"
                :class="{ active: sortBy === 'default' }"
                @click="selectSort('default')"
              >
                默认排序
              </div>
              <div
                class="filter-option"
                :class="{ active: sortBy === 'price-asc' }"
                @click="selectSort('price-asc')"
              >
                价格从低到高
              </div>
              <div
                class="filter-option"
                :class="{ active: sortBy === 'price-desc' }"
                @click="selectSort('price-desc')"
              >
                价格从高到低
              </div>
              <div
                class="filter-option"
                :class="{ active: sortBy === 'sales' }"
                @click="selectSort('sales')"
              >
                销量从高到低
              </div>
            </div>
          </div>

          <el-button type="danger" plain style="width: 100%; margin-top: 16px;" @click="resetFilters">
            <el-icon><RefreshLeft /></el-icon>
            重置筛选
          </el-button>
        </aside>

        <!-- 右侧商品列表 -->
        <main class="product-main">
          <div class="result-header">
            <div class="result-info">
              <span class="result-count">找到 <strong>{{ filteredProducts.length }}</strong> 件商品</span>
              <span v-if="keyword" class="search-keyword">搜索: "{{ keyword }}"</span>
            </div>
          </div>

          <div v-if="loading" class="loading-container">
            <el-skeleton animated :rows="8" />
          </div>

          <div v-else-if="filteredProducts.length === 0" class="empty-state">
            <div class="empty-icon">🔍</div>
            <h3>没有找到相关商品</h3>
            <p>试试其他搜索词或筛选条件</p>
          </div>

          <div v-else class="product-grid">
            <div
              v-for="product in filteredProducts"
              :key="product.id"
              class="product-card-modern"
              @click="goDetail(product.id)"
            >
              <div class="product-image">
                <img :src="product.imageUrl || defaultImg" :alt="product.name" />
                <div class="product-overlay">
                  <el-button type="primary" circle @click.stop="addToCart(product.id)">
                    <el-icon><ShoppingCart /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="product-info">
                <h4 class="product-name">{{ product.name }}</h4>
                <div class="product-meta">
                  <span class="product-price">￥{{ product.price }}</span>
                  <span class="product-sales">已售 {{ product.sales || 0 }}</span>
                </div>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search, ShoppingCart, User, RefreshLeft } from '@element-plus/icons-vue';
import { apiProducts, apiCartAdd, apiCategoryTree } from '../../api/index.js';

const route = useRoute();
const router = useRouter();

const products = ref([]);
const categories = ref([]);
const loading = ref(false);
const keyword = ref(route.query.keyword || '');
const selectedCategory = ref(route.query.categoryId ? Number(route.query.categoryId) : null);
const priceRange = ref(null);
const sortBy = ref('default');
const defaultImg = 'https://via.placeholder.com/250?text=Snack';

// 加载商品
const loadProducts = async () => {
  loading.value = true;
  try {
    const params = {};
    if (selectedCategory.value) params.categoryId = selectedCategory.value;
    if (keyword.value) params.keyword = keyword.value;
    const res = await apiProducts(params);
    products.value = res.data.data || [];
  } finally {
    loading.value = false;
  }
};

// 加载分类
const loadCategories = async () => {
  try {
    const res = await apiCategoryTree();
    const tree = res.data.data || [];
    // 扁平化分类树
    const flatCategories = [];
    tree.forEach(parent => {
      flatCategories.push({ id: parent.id, name: parent.name });
      if (parent.children && parent.children.length > 0) {
        parent.children.forEach(child => {
          flatCategories.push({ id: child.id, name: child.name });
        });
      }
    });
    categories.value = flatCategories;
  } catch (e) {
    console.error('Failed to load categories', e);
  }
};

// 筛选和排序后的商品列表
const filteredProducts = computed(() => {
  let result = [...products.value];

  // 价格筛选
  if (priceRange.value) {
    if (priceRange.value === '0-10') {
      result = result.filter(p => p.price >= 0 && p.price <= 10);
    } else if (priceRange.value === '10-20') {
      result = result.filter(p => p.price > 10 && p.price <= 20);
    } else if (priceRange.value === '20-50') {
      result = result.filter(p => p.price > 20 && p.price <= 50);
    } else if (priceRange.value === '50+') {
      result = result.filter(p => p.price > 50);
    }
  }

  // 排序
  if (sortBy.value === 'price-asc') {
    result.sort((a, b) => a.price - b.price);
  } else if (sortBy.value === 'price-desc') {
    result.sort((a, b) => b.price - a.price);
  } else if (sortBy.value === 'sales') {
    result.sort((a, b) => (b.sales || 0) - (a.sales || 0));
  }

  return result;
});

// 搜索
const handleSearch = () => {
  loadProducts();
};

// 选择分类
const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId;
  loadProducts();
};

// 选择价格区间
const selectPriceRange = (range) => {
  priceRange.value = range;
};

// 选择排序方式
const selectSort = (sort) => {
  sortBy.value = sort;
};

// 重置筛选
const resetFilters = () => {
  keyword.value = '';
  selectedCategory.value = null;
  priceRange.value = null;
  sortBy.value = 'default';
  loadProducts();
};

// 跳转到详情
const goDetail = (id) => {
  router.push({ name: 'ProductDetail', params: { id } });
};

// 加入购物车
const addToCart = async (productId) => {
  try {
    await apiCartAdd({ productId, quantity: 1 });
    ElMessage.success('已加入购物车');
  } catch (e) {
    // 错误已在拦截器处理
  }
};

onMounted(() => {
  loadProducts();
  loadCategories();
});
</script>

<style scoped>
.product-list-page {
  min-height: 100vh;
  background: var(--bg-page);
}

/* 顶部导航栏 */
.top-nav {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: var(--shadow-base);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-xl);
  padding: var(--spacing-base) 0;
}

.nav-title {
  margin: 0;
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: white;
  cursor: pointer;
  white-space: nowrap;
  transition: all var(--transition-fast);
}

.nav-title:hover {
  transform: scale(1.05);
}

.nav-search {
  flex: 1;
  max-width: 600px;
}

.nav-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.nav-actions .el-button {
  color: white;
  border-color: rgba(255, 255, 255, 0.3);
}

.nav-actions .el-button:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: white;
}

/* 主布局 */
.main-layout {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: var(--spacing-xl);
  padding: var(--spacing-xl) 0;
}

/* 筛选侧边栏 */
.filter-sidebar {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-lg);
  height: fit-content;
  position: sticky;
  top: 80px;
}

.filter-section {
  margin-bottom: var(--spacing-xl);
}

.filter-section:last-child {
  margin-bottom: 0;
}

.filter-title {
  margin: 0 0 var(--spacing-base);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  padding-bottom: var(--spacing-sm);
  border-bottom: 2px solid var(--primary-color);
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.filter-option {
  padding: var(--spacing-sm) var(--spacing-base);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  color: var(--text-regular);
  font-size: var(--font-size-sm);
}

.filter-option:hover {
  background: var(--primary-lighter);
  color: var(--primary-color);
}

.filter-option.active {
  background: var(--primary-color);
  color: white;
  font-weight: var(--font-weight-medium);
}

/* 主内容区 */
.product-main {
  min-height: 600px;
}

.result-header {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  padding: var(--spacing-base) var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.result-count {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
}

.result-count strong {
  color: var(--primary-color);
  font-size: var(--font-size-lg);
}

.search-keyword {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

/* 商品网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: var(--spacing-lg);
}

/* 空状态 */
.empty-state {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--spacing-3xl);
  text-align: center;
  box-shadow: var(--shadow-base);
}

.empty-icon {
  font-size: 80px;
  margin-bottom: var(--spacing-base);
  opacity: 0.5;
}

.empty-state h3 {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-2xl);
  color: var(--text-primary);
}

.empty-state p {
  margin: 0;
  color: var(--text-secondary);
}

.loading-container {
  background: white;
  border-radius: var(--radius-md);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-base);
}

/* 商品卡片增强 */
.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: var(--spacing-xs);
}

.product-sales {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

/* 响应式 */
@media (max-width: 992px) {
  .main-layout {
    grid-template-columns: 1fr;
  }
  
  .filter-sidebar {
    position: static;
  }
  
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  }
}

@media (max-width: 768px) {
  .nav-content {
    flex-wrap: wrap;
  }
  
  .nav-search {
    order: 3;
    width: 100%;
    max-width: 100%;
    margin-top: var(--spacing-sm);
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-sm);
  }
}
</style>
