import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCart } from '../hooks/useCart';
import CartItem from '../components/CartItem';
import EmptyState from '../components/EmptyState';
import LoadingState from '../components/LoadingState';
import { checkout } from '../services/orderService';
import { extractErrorMessage } from '../services/api';
import './Cart.css';

export default function Cart() {
  const { items, total, loading, updateQuantity, remove, refresh } = useCart();
  const [checkingOut, setCheckingOut] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleCheckout = async () => {
    setError('');
    setCheckingOut(true);
    try {
      const order = await checkout();
      await refresh();
      navigate('/orders', { state: { justPlacedOrderId: order.id } });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setCheckingOut(false);
    }
  };

  if (loading) return <LoadingState label="Loading your cart…" />;

  if (items.length === 0) {
    return (
      <EmptyState
        title="Your cart is empty"
        subtitle="Browse the catalogue and add a few books you love."
        action={<button className="bn-btn bn-btn-primary" onClick={() => navigate('/books')}>Browse books</button>}
      />
    );
  }

  return (
    <div className="bn-cart-page">
      <h1>Your Cart</h1>
      {error && <div className="bn-alert bn-alert-error">{error}</div>}

      <div className="bn-panel">
        {items.map((item) => (
          <CartItem key={item.id} item={item} onUpdateQuantity={updateQuantity} onRemove={remove} />
        ))}
      </div>

      <div className="bn-cart-summary bn-panel">
        <div className="bn-cart-summary__row">
          <span>Total</span>
          <strong>₹{total.toFixed(2)}</strong>
        </div>
        <p className="bn-cart-summary__note">Checkout is a simulation — no real payment is processed.</p>
        <button className="bn-btn bn-btn-primary bn-btn-full" disabled={checkingOut} onClick={handleCheckout}>
          {checkingOut ? 'Placing order…' : 'Checkout'}
        </button>
      </div>
    </div>
  );
}
