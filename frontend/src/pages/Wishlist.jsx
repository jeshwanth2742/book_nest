import React, { useEffect, useState } from 'react';
import { getWishlist, removeFromWishlist } from '../services/wishlistService';
import { useCart } from '../hooks/useCart';
import BookCover from '../components/BookCover';
import LoadingState from '../components/LoadingState';
import EmptyState from '../components/EmptyState';
import { Link, useNavigate } from 'react-router-dom';
import { extractErrorMessage } from '../services/api';
import './Wishlist.css';

export default function Wishlist() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { add } = useCart();
  const navigate = useNavigate();

  const load = () => {
    setLoading(true);
    getWishlist()
      .then(setItems)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleRemove = async (bookId) => {
    await removeFromWishlist(bookId);
    setItems((prev) => prev.filter((i) => i.book.id !== bookId));
  };

  const handleMoveToCart = async (bookId) => {
    await add(bookId, 1);
    await handleRemove(bookId);
  };

  if (loading) return <LoadingState label="Loading your wishlist…" />;
  if (error) return <div className="bn-alert bn-alert-error">{error}</div>;

  if (items.length === 0) {
    return (
      <EmptyState
        title="Your wishlist is empty"
        subtitle="Tap the heart on any book to save it for later."
        action={<button className="bn-btn bn-btn-primary" onClick={() => navigate('/books')}>Browse books</button>}
      />
    );
  }

  return (
    <div className="bn-wishlist-page">
      <h1>Your Wishlist</h1>
      <div className="bn-wishlist-grid">
        {items.map(({ id, book }) => (
          <div className="bn-wishlist-card bn-card" key={id}>
            <Link to={`/books/${book.id}`} className="bn-wishlist-card__cover">
              <BookCover title={book.title} category={book.category} author={book.author} />
            </Link>
            <div className="bn-wishlist-card__body">
              <Link to={`/books/${book.id}`}><strong>{book.title}</strong></Link>
              <span className="bn-wishlist-card__author">{book.author}</span>
              <span className="bn-wishlist-card__price">₹{book.price}</span>
              <div className="bn-wishlist-card__actions">
                <button className="bn-btn bn-btn-primary" onClick={() => handleMoveToCart(book.id)}>Add to Cart</button>
                <button className="bn-btn bn-btn-ghost" onClick={() => handleRemove(book.id)}>Remove</button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
