import { apiClient } from './client';

export const analyticsApi = {
  getDashboard: async () => {
    const { data } = await apiClient.get('/analytics/dashboard');
    return data.data;
  },
};
