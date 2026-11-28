import { api } from './client'

export const authApi = {
  register: (body) => api('/auth/register', { method: 'POST', body }),
  login: (body) => api('/auth/login', { method: 'POST', body }),
  me: () => api('/auth/me'),
}
export const productApi = {
  list: (params) => api('/products', { params }),
  get: (id) => api(`/products/${id}`),
  reviews: (id) => api(`/products/${id}/reviews`),
  addReview: (id, body) => api(`/products/${id}/reviews`, { method: 'POST', body }),
  categories: () => api('/categories'),
  brands: (category) => api('/brands', { params: { category } }),
  create: (body) => api('/products', { method: 'POST', body }),
  update: (id, body) => api(`/products/${id}`, { method: 'PUT', body }),
  remove: (id) => api(`/products/${id}`, { method: 'DELETE' }),
}
export const cartApi = {
  get: () => api('/cart'),
  add: (productId, quantity) => api('/cart/items', { method: 'POST', body: { productId, quantity } }),
  set: (productId, quantity) => api(`/cart/items/${productId}`, { method: 'PUT', body: { quantity } }),
  remove: (productId) => api(`/cart/items/${productId}`, { method: 'DELETE' }),
  clear: () => api('/cart', { method: 'DELETE' }),
}
export const wishlistApi = {
  get: () => api('/wishlist'),
  add: (id) => api(`/wishlist/${id}`, { method: 'POST' }),
  remove: (id) => api(`/wishlist/${id}`, { method: 'DELETE' }),
}
export const orderApi = {
  place: (body) => api('/orders', { method: 'POST', body }),
  list: () => api('/orders'),
  get: (id) => api(`/orders/${id}`),
  cancel: (id) => api(`/orders/${id}/cancel`, { method: 'POST' }),
}
export const adminApi = {
  stats: () => api('/admin/stats'),
  orders: () => api('/admin/orders'),
  setStatus: (id, status) => api(`/admin/orders/${id}/status`, { method: 'PUT', body: { status } }),
}
