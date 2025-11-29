import axios from 'axios';
import { ElMessage } from 'element-plus';

const http = axios.create({
  baseURL: '/',
  withCredentials: true
});

http.interceptors.response.use(
  (res) => {
    // 检查响应体中的 code 字段
    if (res.data && res.data.code !== undefined && res.data.code !== 0) {
      // 业务逻辑错误，显示错误消息
      ElMessage.error(res.data.msg || '操作失败');
      return Promise.reject(new Error(res.data.msg || '操作失败'));
    }
    return res;
  },
  (error) => {
    if (error.response && error.response.data && error.response.data.msg) {
      ElMessage.error(error.response.data.msg);
    } else {
      ElMessage.error('请求失败');
    }
    return Promise.reject(error);
  }
);

// 用户 & 认证
export const apiRegister = (data) => http.post('/api/auth/register', data);
export const apiLogin = (data) => http.post('/api/auth/login', data);
export const apiLogout = () => http.post('/api/auth/logout');
export const apiUserProfile = () => http.get('/api/user/profile');
export const apiUpdateProfile = (data) => http.put('/api/user/profile', data);
export const apiMemberLevel = () => http.get('/api/user/member-level');

// 管理端认证
export const apiAdminLogin = (data) => http.post('/api/admin/auth/login', data);
export const apiAdminLogout = () => http.post('/api/admin/auth/logout');

// 分类 & 商品
export const apiCategoryTree = () => http.get('/api/categories/tree');
export const apiAdminCategories = () => http.get('/api/admin/categories');
export const apiAdminCreateCategory = (data) => http.post('/api/admin/categories', data);
export const apiAdminUpdateCategory = (id, data) => http.put(`/api/admin/categories/${id}`, data);
export const apiAdminDeleteCategory = (id) => http.delete(`/api/admin/categories/${id}`);

export const apiProducts = (params) => http.get('/api/products', { params });
export const apiProductDetail = (id) => http.get(`/api/products/${id}`);

export const apiAdminProducts = () => http.get('/api/admin/products');
export const apiAdminCreateProduct = (data) => http.post('/api/admin/products', data);
export const apiAdminUpdateProduct = (id, data) => http.put(`/api/admin/products/${id}`, data);
export const apiAdminDeleteProduct = (id) => http.delete(`/api/admin/products/${id}`);
export const apiAdminOnSale = (id) => http.put(`/api/admin/products/${id}/on-sale`);
export const apiAdminOffSale = (id) => http.put(`/api/admin/products/${id}/off-sale`);

// 购物车
export const apiCartList = () => http.get('/api/cart');
export const apiCartAdd = (data) => http.post('/api/cart', data);
export const apiCartUpdate = (data) => http.put('/api/cart', data);
export const apiCartDelete = (id) => http.delete(`/api/cart/${id}`);

// 订单
export const apiCheckout = () => http.post('/api/orders/checkout');
export const apiPayOrder = (id, payType) => http.post(`/api/orders/${id}/pay`, null, { params: { payType } });
export const apiOrders = () => http.get('/api/orders');
export const apiOrderDetail = (id) => http.get(`/api/orders/${id}`);
export const apiOrderRefund = (id) => http.post(`/api/orders/${id}/refund`);

// 积分 & 积分商城
export const apiPointsMall = () => http.get('/api/points/mall');
export const apiPointsExchange = (productId) => http.post('/api/points/exchange', null, { params: { productId } });
export const apiPointsRankTop10 = () => http.get('/api/points/rank/top10');
export const apiPointsLogs = () => http.get('/api/points/logs');
export const apiExchangeOrders = () => http.get('/api/points/exchange-orders');

// 秒杀
export const apiFlashSaleActive = () => http.get('/api/flash-sale/active');
export const apiBuyFlashSale = (data) => http.post('/api/flash-sale/buy', data);

// 管理端 - 订单
export const apiAdminOrders = (params) => http.get('/api/admin/orders', { params });
export const apiAdminOrderDetail = (id) => http.get(`/api/admin/orders/${id}`);
export const apiAdminShipOrder = (id) => http.post(`/api/admin/orders/${id}/ship`);
export const apiAdminApproveRefund = (id) => http.post(`/api/admin/orders/${id}/refund/approve`);
export const apiAdminRejectRefund = (id) => http.post(`/api/admin/orders/${id}/refund/reject`);

// 管理端 - 用户
export const apiAdminUsers = () => http.get('/api/admin/users');
export const apiAdminDisableUser = (id) => http.post(`/api/admin/users/${id}/disable`);
export const apiAdminEnableUser = (id) => http.post(`/api/admin/users/${id}/enable`);
export const apiAdminUserIntegralLogs = (id) => http.get(`/api/admin/users/${id}/integral-logs`);
export const apiAdminRechargeUserBalance = (id, amount) =>
  http.post(`/api/admin/users/${id}/recharge`, null, { params: { amount } });

// 管理端 - 统计
export const apiStatDailySales = (params) => http.get('/api/admin/stat/sales/daily', { params });
export const apiStatHotProducts = (params) => http.get('/api/admin/stat/product/hot', { params });
export const apiStatUserGrowth = (params) => http.get('/api/admin/stat/user/growth', { params });

// 管理端 - 秒杀
export const apiAdminFlashSales = () => http.get('/api/admin/flash-sale');
export const apiAdminCreateFlashSale = (data) => http.post('/api/admin/flash-sale', data);
export const apiAdminEnableFlashSale = (id) => http.put(`/api/admin/flash-sale/${id}/enable`);
export const apiAdminDisableFlashSale = (id) => http.put(`/api/admin/flash-sale/${id}/disable`);
export const apiAdminDeleteFlashSale = (id) => http.delete(`/api/admin/flash-sale/${id}`);

// 管理端 - 积分商城
export const apiAdminPointsProducts = () => http.get('/api/admin/points');
export const apiAdminPointsProduct = (id) => http.get(`/api/admin/points/${id}`);
export const apiAdminCreatePointsProduct = (data) => http.post('/api/admin/points', data);
export const apiAdminUpdatePointsProduct = (id, data) => http.put(`/api/admin/points/${id}`, data);
export const apiAdminDeletePointsProduct = (id) => http.delete(`/api/admin/points/${id}`);
export const apiAdminUploadImage = (formData) => http.post('/api/admin/points/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
});
