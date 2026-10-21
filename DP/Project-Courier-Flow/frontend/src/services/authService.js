import { request, setStoredUser, getStoredUser } from './api';

export const authService = {
  async login(email, password) {
    const data = await request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    if (data.success) {
      setStoredUser(data);
    }
    return data;
  },

  logout() {
    setStoredUser(null);
  },

  getCurrentUser() {
    return getStoredUser();
  },
};
