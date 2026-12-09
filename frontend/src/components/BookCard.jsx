import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import BookCover from './BookCover';
import { useCart } from '../hooks/useCart';
import { useAuth } from '../hooks/useAuth';
import './BookCard.css';

export default function BookCard({ book, onToggleWishlist, isWishlisted, matchScore }) {
  const { add } = useCart();
  const { isAuthenticated } = useAuth();
  const [busy, setBusy] = useState(false);

  const handleAddToCart = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (!isAuthenticated) return;
    setBusy(true);
    try {
      await add(book.id, 1);
    } finally {
      setBusy(false);
    }
  };

  const handleWishlist = (e) => {
    e.preventDefault();
    e.stopPropagation();
    onToggleWishlist?.(book);
  };

  return (
    <Link to={`/books/${book.id}`} className="bn-book-card">
      <div className="bn-book-card__cover">
        <BookCover title={book.title} category={book.category} author={book.author} />
        {typeof matchScore === 'number' && matchScore > 0 && (
          <span className="bn-book-card__match">{Math.min(99, matchScore)}% match</span>
        )}
        {onToggleWishlist && (
          <button
            className={`bn-book-card__wishlist ${isWishlisted ? 'is-active' : ''}`}
            onClick={handleWishlist}
            aria-label="Toggle wishlist"
            type="button"
          >
            {isWishlisted ? '♥' : '♡'}
          </button>
        )}
      </div>
      <div className="bn-book-card__body">
        <span className="bn-pill">{book.category}</span>
        <h4 className="bn-book-card__title">{book.title}</h4>
        <p className="bn-book-card__author">{book.author}</p>
        <div className="bn-book-card__meta">
          <span className="bn-book-card__rating">★ {book.rating?.toFixed(1)}</span>
          <span className="bn-book-card__price">₹{book.price}</span>
        </div>
        {isAuthenticated && (
          <button className="bn-btn bn-btn-secondary bn-btn-full" onClick={handleAddToCart} disabled={busy} type="button">
            {busy ? 'Adding…' : 'Add to Cart'}
          </button>
        )}
      </div>
    </Link>
  );
}
