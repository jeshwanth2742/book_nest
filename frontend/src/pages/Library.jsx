import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getOrders } from '../services/orderService';
import BookCover from '../components/BookCover';
import LoadingState from '../components/LoadingState';
import EmptyState from '../components/EmptyState';
import { extractErrorMessage } from '../services/api';
import './Library.css';

export default function Library() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getOrders()
      .then((orders) => {
        const seen = new Map();
        orders.forEach((order) => {
          order.items.forEach((item) => {
            if (!seen.has(item.bookId)) {
              seen.set(item.bookId, item);
            }
          });
        });
        setBooks(Array.from(seen.values()));
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingState label="Opening your library…" />;
  if (error) return <div className="bn-alert bn-alert-error">{error}</div>;

  if (books.length === 0) {
    return (
      <EmptyState
        title="Your library is empty"
        subtitle="Books you purchase will appear here so you can revisit them anytime."
        action={<Link to="/books" className="bn-btn bn-btn-primary">Browse the catalogue</Link>}
      />
    );
  }

  return (
    <div className="bn-library-page">
      <h1>My Library</h1>
      <p className="bn-library-subtitle">Every book you've purchased on BookNest.</p>
      <div className="bn-library-grid">
        {books.map((item) => (
          <Link to={`/books/${item.bookId}`} key={item.bookId} className="bn-library-item">
            <div className="bn-library-item__cover">
              <BookCover title={item.title} />
            </div>
            <span>{item.title}</span>
          </Link>
        ))}
      </div>
    </div>
  );
}
