import React, { createContext, useCallback, useEffect, useState } from 'react';
import * as cartService from '../services/cartService';
import { useAuth } from '../hooks/useAuth';

export const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);

  const refresh = useCallback(async () => {
    if (!isAuthenticated) {
      setItems([]);
      return;
    }
    setLoading(true);
    try {
      const data = await cartService.getCart();
      setItems(data);
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const add = useCallback(async (bookId, quantity = 1) => {
    const data = await cartService.addToCart(bookId, quantity);
    setItems(data);
    return data;
  }, []);

  const updateQuantity = useCallback(async (bookId, quantity) => {
    const data = await cartService.updateCartQuantity(bookId, quantity);
    setItems(data);
    return data;
  }, []);

  const remove = useCallback(async (bookId) => {
    const data = await cartService.removeFromCart(bookId);
    setItems(data);
    return data;
  }, []);

  const count = items.reduce((sum, item) => sum + item.quantity, 0);
  const total = items.reduce((sum, item) => sum + item.subtotal, 0);

  return (
    <CartContext.Provider value={{ items, count, total, loading, refresh, add, updateQuantity, remove }}>
      {children}
    </CartContext.Provider>
  );
}
