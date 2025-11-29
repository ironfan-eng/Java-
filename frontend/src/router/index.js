import { createRouter, createWebHistory } from 'vue-router';
import { ElMessage } from 'element-plus';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/user/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/user/Register.vue')
  },
  {
    path: '/products',
    name: 'ProductList',
    component: () => import('../views/user/ProductList.vue')
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('../views/user/ProductDetail.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/user/Cart.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: () => import('../views/user/OrderConfirm.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/user/OrderList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user/center',
    name: 'UserCenter',
    component: () => import('../views/user/UserCenter.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/points-mall',
    name: 'PointsMall',
    component: () => import('../views/user/PointsMall.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/flash-sale',
    name: 'FlashSale',
    component: () => import('../views/user/FlashSale.vue')
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('../views/admin/AdminLogin.vue')
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'products',
        name: 'AdminProduct',
        component: () => import('../views/admin/AdminProduct.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrder',
        component: () => import('../views/admin/AdminOrder.vue')
      },
      {
        path: 'users',
        name: 'AdminUser',
        component: () => import('../views/admin/AdminUser.vue')
      },
      {
        path: 'categories',
        name: 'AdminCategory',
        component: () => import('../views/admin/AdminCategory.vue')
      },
      {
        path: 'flash-sale',
        name: 'AdminFlashSale',
        component: () => import('../views/admin/AdminFlashSale.vue')
      },
      {
        path: 'points',
        name: 'AdminPoints',
        component: () => import('../views/admin/AdminPoints.vue')
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const userToken = localStorage.getItem('token');
  const adminToken = localStorage.getItem('adminToken');

  if (to.meta.requiresAuth && !userToken) {
    next({ name: 'Login' });
    return;
  }

  if (to.meta.requiresAdmin && !adminToken) {
    if (userToken) {
      // 已登录普通用户，禁止进入后台
      ElMessage.error('当前用户不是管理员，无法进入后台');
      next({ name: 'Home' });
    } else {
      // 未登录，跳转到管理员登录
      ElMessage.error('请先登录管理员账号');
      next({ name: 'AdminLogin' });
    }
    return;
  }

  next();
});

export default router;
