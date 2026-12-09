import api from './api';

export async function listBooks({ query, category, minPrice, maxPrice, difficulty, page = 0, size = 12, sort } = {}) {
  const params = { query, category, minPrice, maxPrice, difficulty, page, size, sort };
  Object.keys(params).forEach((key) => (params[key] === undefined || params[key] === '') && delete params[key]);
  const { data } = await api.get('/books', { params });
  return data; // Spring Page: { content, totalElements, totalPages, number, size, ... }
}

export async function getBook(id) {
  const { data } = await api.get(`/books/${id}`);
  return data;
}

export async function createBook(payload) {
  const { data } = await api.post('/books', payload);
  return data;
}

export async function updateBook(id, payload) {
  const { data } = await api.put(`/books/${id}`, payload);
  return data;
}

export async function deleteBook(id) {
  await api.delete(`/books/${id}`);
}
