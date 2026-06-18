import { apiClient } from './client';

export const aiAgentsApi = {
  list: async () => {
    const { data } = await apiClient.get('/ai/agents');
    return data.data;
  },

  get: async (id) => {
    const { data } = await apiClient.get(`/ai/agents/${id}`);
    return data.data;
  },

  create: async (agent) => {
    const { data } = await apiClient.post('/ai/agents', agent);
    return data.data;
  },

  update: async (id, agent) => {
    const { data } = await apiClient.put(`/ai/agents/${id}`, agent);
    return data.data;
  },

  delete: async (id) => {
    await apiClient.delete(`/ai/agents/${id}`);
  },
};
