import api from './api';

export async function getRecommendations(limit = 8) {
  const { data } = await api.get('/recommendations', { params: { limit } });
  return data;
}
