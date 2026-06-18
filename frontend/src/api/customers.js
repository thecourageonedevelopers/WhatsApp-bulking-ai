import { apiClient } from './client';

export const customersApi = {
  list: async (params) => {
    const { data } = await apiClient.get('/customers', { params });
    return data.data;
  },

  get: async (id) => {
    const { data } = await apiClient.get(`/customers/${id}`);
    return data.data;
  },

  create: async (customer) => {
    const { data } = await apiClient.post('/customers', customer);
    return data.data;
  },

  update: async (id, patch) => {
    const { data } = await apiClient.patch(`/customers/${id}`, patch);
    return data.data;
  },

  delete: async (id) => {
    await apiClient.delete(`/customers/${id}`);
  },
};
