import React, { useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { getOrders } from '../services/orderService';
import LoadingState from '../components/LoadingState';
import EmptyState from '../components/EmptyState';
import { extractErrorMessage } from '../services/api';
import './Orders.css';

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const location = useLocation();
  const justPlacedOrderId = location.state?.justPlacedOrderId;

  useEffect(() => {
    getOrders()
      .then(setOrders)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingState label="Loading your orders…" />;
  if (error) return <div className="bn-alert bn-alert-error">{error}</div>;

  if (orders.length === 0) {
    return <EmptyState title="No orders yet" subtitle="Your order history will show up here once you check out." />;
  }

  return (
    <div className="bn-orders-page">
      <h1>Order History</h1>
      {justPlacedOrderId && (
        <div className="bn-alert bn-alert-success">Order #{justPlacedOrderId} placed successfully!</div>
      )}
      <div className="bn-orders-list">
        {orders.map((order) => (
          <div className="bn-order-card bn-panel" key={order.id}>
            <div className="bn-order-card__header">
              <div>
                <strong>Order #{order.id}</strong>
                <span className="bn-order-card__date">
                  {new Date(order.createdAt).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })}
                </span>
              </div>
              <span className="bn-pill">{order.status}</span>
            </div>
            <ul className="bn-order-card__items">
              {order.items.map((item) => (
                <li key={item.bookId}>
                  <span>{item.title}</span>
                  <span>× {item.quantity}</span>
                  <span>₹{item.price}</span>
                </li>
              ))}
            </ul>
            <div className="bn-order-card__total">
              <span>Total</span>
              <strong>₹{order.totalAmount}</strong>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
