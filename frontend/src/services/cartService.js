import api from './api';

export async function getCart() {
  const { data } = await api.get('/cart');
  return data;
}

export async function addToCart(bookId, quantity = 1) {
  const { data } = await api.post('/cart', { bookId, quantity });
  return data;
}

export async function updateCartQuantity(bookId, quantity) {
  const { data } = await api.put(`/cart/${bookId}`, { quantity });
  return data;
}

export async function removeFromCart(bookId) {
  const { data } = await api.delete(`/cart/${bookId}`);
  return data;
}
