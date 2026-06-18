import { apiClient } from './client';

export const knowledgeBaseApi = {
  list: async (params) => {
    const { data } = await apiClient.get('/knowledge', { params });
    return data.data;
  },

  get: async (id) => {
    const { data } = await apiClient.get(`/knowledge/${id}`);
    return data.data;
  },

  create: async (document) => {
    const { data } = await apiClient.post('/knowledge', document);
    return data.data;
  },

  delete: async (id) => {
    await apiClient.delete(`/knowledge/${id}`);
  },
};
