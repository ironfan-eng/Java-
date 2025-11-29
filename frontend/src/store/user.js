import { defineStore } from 'pinia';
import { apiUserProfile, apiLogout } from '../api/index.js';

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null
  }),
  actions: {
    async fetchProfile() {
      const res = await apiUserProfile();
      this.user = res.data.data;
    },
    setUser(user) {
      this.user = user;
    },
    async logout() {
      await apiLogout();
      this.user = null;
      localStorage.removeItem('token');
    }
  }
});
