import { apiClient } from './client';

export const conversationsApi = {
  list: async (params) => {
    const { data } = await apiClient.get('/conversations', { params });
    return data.data;
  },

  get: async (id) => {
    const { data } = await apiClient.get(`/conversations/${id}`);
    return data.data;
  },

  getMessages: async (id, params) => {
    const { data } = await apiClient.get(`/conversations/${id}/messages`, { params });
    return data.data;
  },

  resolve: async (id) => {
    const { data } = await apiClient.post(`/conversations/${id}/resolve`);
    return data.data;
  },

  assign: async (id, agentId) => {
    const { data } = await apiClient.post(`/conversations/${id}/assign`, null, {
      params: { agentId },
    });
    return data.data;
  },

  toggleAiMode: async (id, enabled) => {
    const { data } = await apiClient.patch(`/conversations/${id}/ai-mode`, null, {
      params: { enabled },
    });
    return data.data;
  },
};
