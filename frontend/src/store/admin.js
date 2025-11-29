import { defineStore } from 'pinia';

export const useAdminStore = defineStore('admin', {
  state: () => ({
    adminInfo: null
  }),
  actions: {
    setAdminInfo(info) {
      this.adminInfo = info;
    },
    logout() {
      this.adminInfo = null;
      localStorage.removeItem('adminToken');
    }
  }
});
