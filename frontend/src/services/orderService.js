import api from './api';

export async function checkout() {
  const { data } = await api.post('/orders/checkout');
  return data;
}

export async function getOrders() {
  const { data } = await api.get('/orders');
  return data;
}

export async function getOrder(id) {
  const { data } = await api.get(`/orders/${id}`);
  return data;
}
