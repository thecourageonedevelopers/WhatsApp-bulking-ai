import { apiClient } from './client';

export const authApi = {
  login: async (email, password) => {
    const { data } = await apiClient.post('/auth/login', { email, password });
    return data.data;
  },

  register: async (payload) => {
    const { data } = await apiClient.post('/auth/register', payload);
    return data.data;
  },

  logout: async () => {
    await apiClient.post('/auth/logout');
  },
};
