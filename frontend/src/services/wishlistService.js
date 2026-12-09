import api from './api';

export async function getWishlist() {
  const { data } = await api.get('/wishlist');
  return data;
}

export async function addToWishlist(bookId) {
  const { data } = await api.post(`/wishlist/${bookId}`);
  return data;
}

export async function removeFromWishlist(bookId) {
  const { data } = await api.delete(`/wishlist/${bookId}`);
  return data;
}
