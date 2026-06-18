import { apiClient } from './client';

export const ticketsApi = {
  list: async (params) => {
    const { data } = await apiClient.get('/tickets', { params });
    return data.data;
  },

  get: async (id) => {
    const { data } = await apiClient.get(`/tickets/${id}`);
    return data.data;
  },

  create: async (ticket) => {
    const { data } = await apiClient.post('/tickets', ticket);
    return data.data;
  },

  update: async (id, patch) => {
    const { data } = await apiClient.patch(`/tickets/${id}`, patch);
    return data.data;
  },

  getComments: async (id) => {
    const { data } = await apiClient.get(`/tickets/${id}/comments`);
    return data.data;
  },

  addComment: async (id, content, isInternal = false) => {
    const { data } = await apiClient.post(`/tickets/${id}/comments`, {
      content,
      internal: isInternal,
    });
    return data.data;
  },

  delete: async (id) => {
    await apiClient.delete(`/tickets/${id}`);
  },
};
